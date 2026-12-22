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

### 1. 启动 llama-server（开启 MCP 代理）

* 本机启动示例：

```bash
.\llama\llama-server.exe -m ".\qwen3\Qwen3-0.6B-Q8_0.gguf" --ui-mcp-proxy --ui-mcp-proxy-allow-private-urls --host 127.0.0.1 --port 18024
```

> 说明：llama.cpp v1.0.0 起的 SSRF 安全修复默认禁止 MCP 代理访问 `localhost`/私网地址，
> 所以连本机 MCP 需加 `--ui-mcp-proxy-allow-private-urls`（b12580 引入）放行私有地址。
> 备份：官方其实更推荐别走代理、直接在 mcpDemo 侧开 CORS，然后在 Web UI 里关掉「Use llama-server proxy」，让浏览器直连。这样不用放开 SSRF 防护。

### 2. 在 Web UI 中添加 MCP 服务器

1. 浏览器打开 `http://localhost:18024`；
2. 进入 `Settings → MCP → Add New Server`；此时可看到配置`stdio mcp`的教程，但这个不是我们要看的，往下滑会让填`URL`
3. 填入本项目地址：`http://localhost:23048/mcp`；
4. 开启「Use llama-server proxy」（用于解决跨域 CORS）。

添加成功后，`save_db_config` / `list_db_config` / `query_table_ddl` 三个工具即可被本地模型调用。

### 附：原生 stdio 配置（仅参考，不适用于本项目）

* `llama-server` 原生 MCP 使用 Cursor 兼容的 `mcp.json` 配置 stdio 子进程：
* 相关接入教程：进入 `Settings → MCP → Add New Server`；此时可看到配置`stdio mcp`的教程

> 本项目走 HTTP 而非 stdio，上述 stdio 配置无法直接用于 mcpDemo；接入本项目请用上文 Web UI 代理方式。
