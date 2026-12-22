# MCP 交互模板（核心学习点）

`config/McpServerConfig.java` 是官方 MCP Java SDK 的**标准四步模板**，也是本项目最值得学习的地方：

```java
// 1. 创建传输层（Streamable HTTP，端点 /mcp）
HttpServletStreamableServerTransportProvider transport =
        HttpServletStreamableServerTransportProvider.builder()
                .jsonMapper(McpJsonDefaults.getMapper())
                .mcpEndpoint("/mcp")
                .build();

// 2. 构建同步 MCP Server，声明 serverInfo 与能力
McpSyncServer server = McpServer.sync(transport)
        .serverInfo("mcp-demo", "1.0.0")
        .capabilities(ServerCapabilities.builder().tools(true).build())
        // 3. 注册工具：工具元信息(Tool) + 处理器(BiFunction)
        .toolCall(DbTools.saveDbConfig(), (exchange, request) -> {
            // request.arguments() 拿到 JSON 入参
            return CallToolResult.builder().addTextContent("...").build();
        })
        .build();

// 4. 将传输 Provider 注册为 Servlet，暴露 HTTP 端点
new ServletRegistrationBean<>(transport, "/mcp");
```

## 关键 API 一览

| 类 | 作用 |
| --- | --- |
| `McpServer.sync(transport)` | 构建同步 MCP Server |
| `McpSchema.Tool` | 工具元信息（name / description / inputSchema） |
| `McpSchema.CallToolRequest` | 工具调用请求（`arguments()` 取入参） |
| `McpSchema.CallToolResult` | 工具返回结果（`addTextContent` + `isError`） |
| `ServerCapabilities.tools(true)` | 声明服务支持「工具」能力 |

## 工具定义

工具元信息集中在 `mcp/DbTools.java`，每个工具由「名称 + 描述 + JSON Schema 入参」构成，注册时传给 `.toolCall(...)`。

> 返回值的注意点：MCP本质上只返回文本，
> 标准内二进制内容（图片、二进制资源）需要 base64 编码；协议通过不同内容块类型区分文本、图像、资源链接等。