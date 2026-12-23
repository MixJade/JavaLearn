# 手动调用 MCP 服务

启动本服务后，除了接入 AI 客户端，也可以手动调用验证 MCP 端点。

## 方式一：MCP Inspector（推荐，可视化）

[MCP Inspector](https://github.com/modelcontextprotocol/inspector) 是官方提供的调试工具，通过 npm 直接运行：

```bash
npx @modelcontextprotocol/inspector http://localhost:23048/mcp
```

> 注：如果启动后能看到页面，但一直弹连接失败，可能因为`Transport Type`是默认的`STDIO`，在页面上改成`Streamable HTTP`就行

在 Inspector 中依次调用三个工具（`save_db_config` → `list_db_config` → `query_table_ddl`）即可看到完整效果。

## 方式二：接入 AI 客户端（以 llama-server 为例）

`llama-server` 内置 MCP 支持，可让本地模型调用 MCP 工具。

> **注意传输方式**：本项目是 **Streamable HTTP** 传输；而 `llama-server` 原生的 `--mcp-servers-config` 配置只支持 **stdio 子进程**，无法直接连 HTTP 类型的 MCP。因此本项目需走 `llama-server` 的 **Web UI 代理**方式接入。

### 1. 启动 llama-server

* 本机启动示例：

```bash
.\llama\llama-server.exe -m ".\qwen3\Qwen3-0.6B-Q8_0.gguf" --host 127.0.0.1 --port 18024
```

> 说明：mcpDemo 侧已在 `McpCorsConfig` 中开启 CORS（对 `/mcp` 端点放行跨域并处理 OPTIONS 预检），
> 浏览器可直连 `http://localhost:23048/mcp`，无需经过 `llama-server` 的 MCP 代理，
> 因此也不用加 `--ui-mcp-proxy --ui-mcp-proxy-allow-private-urls` 去放开 SSRF 防护。

### 2. 在 llama-server Web UI 中添加 MCP 服务器

1. 浏览器打开 `http://localhost:18024`；
2. 进入 `Settings → MCP → Add New Server`。页面默认展示的是 `stdio` 类型的配置示例，先不用管它，向下滚动页面即可看到 `URL` 输入框；
3. 填入本项目地址 `http://localhost:23048/mcp`，保存即可。

添加成功后，`save_db_config` / `list_db_config` / `query_table_ddl` 三个工具就能被本地模型调用。

接下来在 Web UI 中向模型提问验证，例如：`查询本地mysql的play库的表结构`。

> 说明：对话需要在 llama-server 的 Web UI 中发起。
> 模型本身并不负责调用工具，真正的工具调用由客户端实现——客户端在与模型对话时把 tools 列表一并传给模型，并解析、执行模型返回的 tool call 结果。换用其他只做纯对话的客户端，模型不会触发工具调用。

### 附：原生 stdio 配置（仅参考，不适用于本项目）

* `llama-server` 原生 MCP 通过 Cursor 兼容的 `mcp.json` 配置 stdio 子进程；
* 配置入口同上：`Settings → MCP → Add New Server`，页面中展示的即是 `stdio` 类型配置示例。

> 本项目走的是 Streamable HTTP 而非 stdio，上述 stdio 配置无法直接用于 mcpDemo；接入本项目请按上文第 2 节在 Web UI 中添加 HTTP 类型的 MCP 服务器。
