# mcpDemo —— MCP（Model Context Protocol）学习 Demo

一个基于**官方 MCP Java SDK**（`io.modelcontextprotocol.sdk:mcp`）的 Spring Boot 学习项目，演示如何用 Java 编写一个**标准 MCP Server**。

核心能力：**查询指定数据库（目前支持 Oracle、MySQL）的表结构，返回结构化实体（JSON 文本）**，供 AI 渲染成表格或建表语句。

## 提供的工具

| 工具名 | 作用 |
| --- | --- |
| `save_db_config` | 写入一条数据库配置 |
| `list_db_config` | 查询当前可查询的数据库配置列表 |
| `query_table_ddl` | 按配置 ID 查询表结构（返回实体 JSON） |
