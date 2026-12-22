package com.demo.metadata;

import com.demo.entity.DbConfig;
import com.demo.service.IDbConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * 目标库表结构查询服务（纯JDBC）
 *
 * <p>用 JDBC 的 DatabaseMetaData 跨数据库读取表名、表注释、字段、主键等元数据，
 * 无需为每种数据库单独写 XML Mapper 或动态构建 SqlSessionFactory。
 * MySQL / Oracle 均走同一条 JDBC 路径，仅在连接参数与 catalog/schema 定位上有细微差异。
 */
@Service
public class TableMetadataService {

    private final IDbConfigService dbConfigService;

    @Autowired
    public TableMetadataService(IDbConfigService dbConfigService) {
        this.dbConfigService = dbConfigService;
    }

    /**
     * 查询指定数据库（按配置 ID 定位）的表结构
     *
     * @param configId   数据库配置 ID
     * @param tableNames 要查询的表名列表，为空则查询全部表
     * @return 表结构信息列表
     */
    public List<TableInfo> queryTables(Integer configId, List<String> tableNames) {
        DbConfig config = dbConfigService.getById(configId);
        if (config == null) {
            throw new IllegalArgumentException("未找到 ID = " + configId + " 的数据库配置，请先调用 save_db_config 或 list_db_config 查询");
        }
        DbType dbType = DbType.fromCode(config.getDbType());
        boolean oracle = dbType == DbType.ORACLE;

        try (Connection conn = DriverManager.getConnection(buildJdbcUrl(config, dbType), buildProperties(config, oracle))) {
            DatabaseMetaData metaData = conn.getMetaData();

            // catalog / schema 定位：Oracle 用 schema（当前用户），MySQL 用 catalog（库名）
            String catalog = oracle ? null : conn.getCatalog();
            String schema = oracle ? resolveOracleSchema(conn, metaData) : null;

            List<String> names = resolveTableNames(metaData, catalog, schema, tableNames, oracle);
            if (names.isEmpty()) {
                throw new IllegalArgumentException("未查询到任何表，请检查数据库连接与账号权限");
            }

            List<TableInfo> result = new ArrayList<>();
            for (String tableName : names) {
                result.add(buildTableInfo(metaData, catalog, schema, tableName));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("连接数据库失败：" + e.getMessage(), e);
        }
    }

    /**
     * 拼接 JDBC URL：MySQL 自动补 UTF-8 编码与 information_schema（用于读取中文注释）
     */
    private String buildJdbcUrl(DbConfig config, DbType dbType) {
        String url = config.getDbUrl();
        if (dbType != DbType.MYSQL || url == null) {
            return url;
        }
        url = appendParam(url, "characterEncoding", "utf8");
        url = appendParam(url, "useInformationSchema", "true");
        return url;
    }

    private String appendParam(String url, String key, String value) {
        if (url.toLowerCase().contains(key.toLowerCase() + "=")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + key + "=" + value;
    }

    /**
     * 连接属性：Oracle 需开启 remarksReporting 才能读到表/字段注释
     */
    private Properties buildProperties(DbConfig config, boolean oracle) {
        Properties props = new Properties();
        props.setProperty("user", config.getUsername());
        props.setProperty("password", config.getPassword());
        if (oracle) {
            props.setProperty("remarksReporting", "true");
        }
        return props;
    }

    private String resolveOracleSchema(Connection conn, DatabaseMetaData metaData) throws SQLException {
        String schema = conn.getSchema();
        return schema != null && !schema.isBlank() ? schema : metaData.getUserName();
    }

    /**
     * 解析要查询的表名：为空则列出全部表，否则规范化用户传入的表名（Oracle 转大写）
     */
    private List<String> resolveTableNames(DatabaseMetaData metaData, String catalog, String schema,
                                           List<String> requested, boolean oracle) throws SQLException {
        List<String> names = new ArrayList<>();
        if (requested == null || requested.isEmpty()) {
            try (ResultSet rs = metaData.getTables(catalog, schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    names.add(rs.getString("TABLE_NAME"));
                }
            }
        } else {
            for (String t : requested) {
                String name = t == null ? "" : t.trim();
                if (name.isEmpty()) {
                    continue;
                }
                names.add(oracle ? name.toUpperCase() : name);
            }
        }
        return names;
    }

    /**
     * 组装单张表的结构信息：表注释 + 字段列表（含主键标记）
     */
    private TableInfo buildTableInfo(DatabaseMetaData metaData, String catalog, String schema, String tableName)
            throws SQLException {
        // 表注释
        String comment = null;
        try (ResultSet rs = metaData.getTables(catalog, schema, tableName, new String[]{"TABLE"})) {
            if (rs.next()) {
                comment = rs.getString("REMARKS");
            }
        }

        // 主键列名集合
        Set<String> pkColumns = new HashSet<>();
        try (ResultSet rs = metaData.getPrimaryKeys(catalog, schema, tableName)) {
            while (rs.next()) {
                pkColumns.add(rs.getString("COLUMN_NAME"));
            }
        }

        // 字段明细
        List<ColumnInfo> columns = new ArrayList<>();
        try (ResultSet rs = metaData.getColumns(catalog, schema, tableName, "%")) {
            int idx = 0;
            while (rs.next()) {
                idx++;
                String columnName = rs.getString("COLUMN_NAME");
                columns.add(new ColumnInfo(
                        idx,
                        columnName,
                        rs.getString("TYPE_NAME"),
                        rs.getInt("COLUMN_SIZE"),
                        rs.getInt("DECIMAL_DIGITS"),
                        rs.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls,
                        rs.getString("REMARKS"),
                        rs.getString("COLUMN_DEF"),
                        pkColumns.contains(columnName)
                ));
            }
        }
        return new TableInfo(tableName, comment, columns);
    }
}
