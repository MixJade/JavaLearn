# 在 WorkBuddy 中接入 MCP

WorkBuddy 通过「MCP 连接器」接入本服务，接入后即可在对话中用自然语言让 AI 自动调用本服务的工具。

## 1. 先启动 mcpDemo

WorkBuddy 通过 HTTP 连接 MCP 端点，因此需要先启动本服务并保持运行：

```bash
java -jar target/mcpDemo-0.0.1-SNAPSHOT.jar
```

启动后 MCP 端点监听 `http://localhost:23048/mcp`。

## 2. 添加自定义 MCP 配置

在 WorkBuddy 中打开「连接器」管理（左下角「+」→ 插件/连接器），找到「自定义连接器」入口，打开 MCP 配置编辑器，把下面这段**合并**进 `mcpServers`（保留已有配置，不要整文件覆盖）：

```json
{
  "mcpServers": {
    "mcp-demo": {
      "type": "streamable-http",
      "url": "http://localhost:23048/mcp"
    }
  }
}
```

- `type` 用 `streamable-http`（本服务采用的新版 Streamable HTTP 协议，不要选旧版 SSE）。
- 若改了端口，把 `url` 里的 `23048` 换成实际端口。

## 3. 信任并确认连接

回到连接器列表，找到 `mcp-demo` 这一行，点击「信任」。状态灯变绿即连接成功（红色则检查地址、端口与 JSON 格式）。

## 4. 新建会话使用

新建一个对话（旧会话不会加载新工具），用自然语言描述即可，WorkBuddy 会自动调用三个工具：

> 使用本地的mcp工具，帮我查一下本地 MySQL 的 play 库有哪些表、字段都是什么

它会先 `save_db_config` 写入连接配置（或直接 `list_db_config` 查已有配置），再 `query_table_ddl` 返回表结构 JSON，AI 会把它整理成易读的表格。
