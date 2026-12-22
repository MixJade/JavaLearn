package com.demo.mcp;

import io.modelcontextprotocol.spec.McpSchema.Tool;

import java.util.List;
import java.util.Map;

/**
 * MCP 工具定义（工具名 + 描述 + JSON Schema 入参）
 *
 * <p>集中管理三个工具的元信息，供 {@code config.McpServerConfig} 注册时使用。
 * 三个工具：
 * <ol>
 *     <li>save_db_config —— 写入数据库配置</li>
 *     <li>list_db_config —— 查询当前可查询的数据库</li>
 *     <li>query_table_ddl —— 查询数据库表结构（返回结构化实体，JSON 文本）</li>
 * </ol>
 */
public final class DbTools {

    private DbTools() {
    }

    /**
     * 工具 1：写入数据库配置
     */
    public static Tool saveDbConfig() {
        return Tool.builder("save_db_config")
                .description("写入一条数据库配置（数据库名称、JDBC URL、用户名、密码、数据库类型），保存后可通过 query_table_ddl 查询该数据库的表结构")
                .inputSchema(objectSchema(Map.of(
                        "dbName", stringSchema("数据库名称（别名，如：本地MySQL）"),
                        "dbUrl", stringSchema("JDBC 连接 URL，如 jdbc:mysql://localhost:3306/mydb 或 jdbc:oracle:thin:@localhost:1521:orcl"),
                        "username", stringSchema("数据库用户名"),
                        "password", stringSchema("数据库密码"),
                        "dbType", enumSchema("数据库类型", List.of("mysql", "oracle"))
                ), List.of("dbName", "dbUrl", "username", "password", "dbType")))
                .build();
    }

    /**
     * 工具 2：查询当前可查询的数据库配置列表
     */
    public static Tool listDbConfig() {
        return Tool.builder("list_db_config")
                .description("查询当前所有已保存、可查询的数据库配置列表（返回 id、数据库名称、类型、URL，不含密码）")
                .inputSchema(objectSchema(Map.of(), List.of()))
                .build();
    }

    /**
     * 工具 3：查询数据库表结构
     */
    public static Tool queryTableDdl() {
        return Tool.builder("query_table_ddl")
                .description("按数据库配置 ID 查询该数据库的表结构，返回结构化实体（表名、表注释、字段列表及字段类型/长度/是否主键/是否可空/默认值/注释）；通过 tableNames 指定要查询的表，为空则查询全部表")
                .inputSchema(objectSchema(Map.of(
                        "id", Map.of("type", "integer", "description", "数据库配置 ID（通过 list_db_config 查询获得）"),
                        "tableNames", Map.of("type", "array", "description", "要查询的表名列表，为空则查询全部表",
                                "items", Map.of("type", "string"))
                ), List.of("id")))
                .build();
    }

    // ==================== JSON Schema 构建辅助 ====================

    private static Map<String, Object> objectSchema(Map<String, Object> properties, List<String> required) {
        return Map.of("type", "object", "properties", properties, "required", required);
    }

    private static Map<String, Object> stringSchema(String description) {
        return Map.of("type", "string", "description", description);
    }

    private static Map<String, Object> enumSchema(String description, List<String> values) {
        return Map.of("type", "string", "description", description, "enum", values);
    }
}
