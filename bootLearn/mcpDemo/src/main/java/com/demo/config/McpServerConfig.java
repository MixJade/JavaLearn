package com.demo.config;

import com.demo.entity.DbConfig;
import com.demo.mcp.DbTools;
import com.demo.metadata.TableInfo;
import com.demo.metadata.TableMetadataService;
import com.demo.service.IDbConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.HttpServletStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 标准 MCP Server 配置
 *
 * <p>这是官方 MCP Java SDK 的标准交互模板，核心步骤：
 * <ol>
 *     <li>创建传输层 {@link HttpServletStreamableServerTransportProvider}（Streamable HTTP，端点 /mcp）；</li>
 *     <li>用 {@link McpServer#sync} 构建同步 MCP Server，声明 serverInfo 与能力（tools）；</li>
 *     <li>通过 {@code toolCall} 注册工具（工具元信息 + 处理器）；</li>
 *     <li>将传输 Provider 注册为 Servlet，暴露 HTTP 端点。</li>
 * </ol>
 */
@Configuration
public class McpServerConfig {

    private static final String SERVER_NAME = "mcp-demo";
    private static final String SERVER_VERSION = "1.0.0";
    private static final Logger log = LoggerFactory.getLogger(McpServerConfig.class);

    /**
     * MCP 的 JSON 映射器（官方 SDK 自带，Jackson3 实现）
     */
    @Bean
    public McpJsonMapper mcpJsonMapper() {
        return McpJsonDefaults.getMapper();
    }

    /**
     * 传输层：Streamable HTTP，端点 /mcp
     */
    @Bean
    public HttpServletStreamableServerTransportProvider transportProvider(McpJsonMapper jsonMapper) {
        return HttpServletStreamableServerTransportProvider.builder()
                .jsonMapper(jsonMapper)
                .mcpEndpoint("/mcp")
                .build();
    }

    /**
     * MCP Server：注册三个工具
     */
    @Bean
    public McpSyncServer mcpSyncServer(HttpServletStreamableServerTransportProvider transportProvider,
                                       IDbConfigService dbConfigService,
                                       TableMetadataService tableMetadataService,
                                       ObjectMapper objectMapper) {
        return McpServer.sync(transportProvider)
                .serverInfo(SERVER_NAME, SERVER_VERSION)
                .capabilities(ServerCapabilities.builder().tools(true).build())
                .toolCall(DbTools.saveDbConfig(), (exchange, request) -> handleSaveDbConfig(request, dbConfigService))
                .toolCall(DbTools.listDbConfig(), (exchange, request) -> handleListDbConfig(request, dbConfigService))
                .toolCall(DbTools.queryTableDdl(), (exchange, request) -> handleQueryTableDdl(request, tableMetadataService, objectMapper))
                .build();
    }

    /**
     * 将传输 Provider 注册为 Servlet，映射到 /mcp
     */
    @Bean
    public ServletRegistrationBean<HttpServletStreamableServerTransportProvider> mcpServlet(
            HttpServletStreamableServerTransportProvider transportProvider) {
        return new ServletRegistrationBean<>(transportProvider, "/mcp");
    }

    // ==================== 工具处理器 ====================

    /** 工具1处理器：写入数据库配置 */
    private CallToolResult handleSaveDbConfig(CallToolRequest request, IDbConfigService service) {
        Map<String, Object> args = request.arguments();
        log.info("[MCP工具调用 写入数据库配置] 入参: dbName={}, dbType={}, dbUrl={}, 用户={}, 密码={}",
                args.get("dbName"), args.get("dbType"), args.get("dbUrl"), args.get("username"), args.get("password"));
        try {
            DbConfig config = new DbConfig();
            config.setDbName(asString(args, "dbName"));
            config.setDbUrl(asString(args, "dbUrl"));
            config.setUsername(asString(args, "username"));
            config.setPassword(asString(args, "password"));
            config.setDbType(asString(args, "dbType"));
            Integer id = service.saveReId(config);
            log.info("[MCP工具调用 写入数据库配置] 成功: dbName={}, 配置ID={}", config.getDbName(), id);
            return ok("保存成功，数据库配置 ID = " + id);
        } catch (Exception e) {
            log.error("[MCP工具调用 写入数据库配置] 失败: dbName={}, dbUrl={}", args.get("dbName"), args.get("dbUrl"), e);
            return error("保存失败: " + e.getMessage());
        }
    }

    /** 工具2处理器：查询可查询的数据库列表 */
    private CallToolResult handleListDbConfig(CallToolRequest request, IDbConfigService service) {
        log.info("[MCP工具调用 list_db_config] 调用");
        try {
            List<DbConfig> list = service.list();
            if (list.isEmpty()) {
                log.info("[MCP工具调用 查询数据库列表] 成功: 暂无配置");
                return ok("暂无已保存的数据库配置，可先调用 save_db_config 添加");
            }
            String body = list.stream()
                    .map(c -> String.format("id=%d | 名称=%s | 类型=%s | url=%s",
                            c.getId(), c.getDbName(), c.getDbType(), c.getDbUrl()))
                    .collect(Collectors.joining("\n"));
            log.info("[MCP工具调用 查询数据库列表] 成功: 共 {} 条配置", list.size());
            return ok("共 " + list.size() + " 条数据库配置：\n" + body);
        } catch (Exception e) {
            log.error("[MCP工具调用 查询数据库列表] 失败", e);
            return error("查询失败: " + e.getMessage());
        }
    }

    /** 工具3处理器：查询表结构，返回实体类 JSON */
    private CallToolResult handleQueryTableDdl(CallToolRequest request, TableMetadataService service, ObjectMapper objectMapper) {
        Map<String, Object> args = request.arguments();
        Integer id = asInt(args, "id");
        List<String> tableNames = asStringList(args, "tableNames");
        log.info("[MCP工具调用 查询表结构] 入参: id={}, tableNames={}", id, tableNames);
        try {
            List<TableInfo> tables = service.queryTables(id, tableNames);
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tables);
            log.info("[MCP工具调用 查询表结构] 成功: id={}, 返回 {} 张表, 结果长度={} 字符", id, tables.size(), json.length());
            return ok("共 " + tables.size() + " 张表：\n" + json);
        } catch (Exception e) {
            log.error("[MCP工具调用 查询表结构] 失败: id={}, tableNames={}", id, tableNames, e);
            return error("查询失败: " + e.getMessage());
        }
    }

    // ==================== 结果与参数辅助 ====================

    private static CallToolResult ok(String text) {
        return CallToolResult.builder().addTextContent(text).build();
    }

    private static CallToolResult error(String text) {
        return CallToolResult.builder().addTextContent(text).isError(true).build();
    }

    private static String asString(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private static Integer asInt(Map<String, Object> args, String key) {
        Object v = args.get(key);
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        return Integer.valueOf(String.valueOf(v));
    }

    private static List<String> asStringList(Map<String, Object> args, String key) {
        Object v = args.get(key);
        if (v == null) {
            return List.of();
        }
        if (v instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return List.of(String.valueOf(v));
    }
}
