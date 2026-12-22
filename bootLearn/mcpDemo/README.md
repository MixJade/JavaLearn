# mcpDemo —— MCP（Model Context Protocol）学习 Demo

一个基于**官方 MCP Java SDK**（`io.modelcontextprotocol.sdk:mcp`）的 Spring Boot 学习项目，
演示如何用 Java 编写一个**标准 MCP Server**，并提供一个实用能力：

> **查询指定数据库（目前仅支持 Oracle、MySQL）的表结构，返回结构化实体（JSON 文本）。**

> 说明：MCP 工具的标准返回值是文本/图片/资源引用，**没有"返回可下载文件"这种交互**。
> 因此本项目不生成 SQL / Excel 文件，而是直接把表结构以实体类（JSON）返回，由客户端/AI 自行渲染成表格或建表语句。

---

## 一、功能概览

本 MCP Server 暴露三个工具（Tool）：

| 工具名 | 作用 | 入参 |
| --- | --- | --- |
| `save_db_config` | 写入一条数据库配置 | dbName、dbUrl、username、password、dbType |
| `list_db_config` | 查询当前可查询的数据库配置列表 | 无 |
| `query_table_ddl` | 按配置 ID 查询表结构（返回实体 JSON） | id、tableNames(可选) |

- 配置库使用 MySQL，保存「数据库名称 / URL 连接 / 用户名 / 密码 / 数据库类型」。
- 查询时通过 `list_db_config` 拿到的 `id` 定位具体数据库，返回表名、表注释、字段列表及字段类型/长度/主键/非空/默认值/注释。

---

## 二、技术栈与目录结构

- JDK 17、Spring Boot 3.1、MyBatis-Plus（仅用于配置库 CRUD）
- 官方 MCP Java SDK `io.modelcontextprotocol.sdk:mcp:2.2.1`
- 目标库元数据查询用**纯 JDBC `DatabaseMetaData`**（无 MyBatis、无 XML Mapper、无动态 SqlSessionFactory）
- 工程结构参照 `bootLearn/bootDemo`

```
mcpDemo
├── pom.xml
├── DB_Backup/建表语句.sql                 # 配置库建表脚本
└── src/main
    ├── java/com/demo
    │   ├── McpDemoApplication.java        # 启动类
    │   ├── config/McpServerConfig.java    # ★ 标准 MCP Server 模板（核心）
    │   ├── mcp/DbTools.java               # ★ 三个工具的定义（名称+描述+JSON Schema）
    │   ├── entity/DbConfig.java           # 配置实体
    │   ├── mapper/DbConfigMapper.java     # 配置库 Mapper
    │   ├── service/…                      # 配置库 CRUD
    │   └── metadata/…                     # ★ JDBC 表结构查询 + 实体（TableInfo/ColumnInfo）
    └── resources
        └── application.yml                # 配置库连接
```

---

## 三、快速开始

### 1. 建配置库

用 MySQL 客户端执行 `DB_Backup/建表语句.sql`（在 `memo` 库中创建 `db_config` 表）：

```bash
# 中文 Windows 建议加 --default-character-set=utf8mb4，避免中文注释乱码
mysql --default-character-set=utf8mb4 -uroot -p memo < DB_Backup/建表语句.sql
```

### 2. 修改配置

按需修改 `src/main/resources/application.yml` 中配置库的连接信息（数据库名 / 账号 / 密码）。

### 3. 启动

```bash
mvn spring-boot:run
```

启动后：
- Spring Boot Web 在 `23048` 端口启动；
- MCP Server 以 **Streamable HTTP** 传输暴露在 `http://localhost:23048/mcp`。

---

## 四、如何测试

### 方式一：MCP Inspector（推荐）

```bash
npx @modelcontextprotocol/inspector http://localhost:23048/mcp
```

在 Inspector 中依次调用三个工具即可看到效果。

### 方式二：接入 AI 客户端

在支持 MCP 的客户端（如 Claude Desktop、Cursor、Cherry Studio 等）中配置：

- 传输类型：HTTP（Streamable HTTP）
- URL：`http://localhost:23048/mcp`

---

## 五、如何在 WorkBuddy 中使用

WorkBuddy 通过「MCP 连接器」接入本服务，接入后即可在对话中用自然语言让 AI 自动调用上面三个工具。

### 1. 先启动 mcpDemo

WorkBuddy 通过 HTTP 连接 MCP 端点，因此需要先启动本服务并保持运行：

```bash
mvn spring-boot:run
# 或打包后运行：java -jar target/mcpDemo-0.0.1-SNAPSHOT.jar
```

启动后 MCP 端点监听 `http://localhost:23048/mcp`。

### 2. 添加自定义 MCP 配置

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

> 也可直接编辑配置文件 `~/.dhjryycpbwb/mcp.json`（Windows 即 `C:/Users/你的用户名/.dhjryycpbwb/mcp.json`），写入同样的内容。

- `type` 用 `streamable-http`（本服务采用的新版 Streamable HTTP 协议，不要选旧版 SSE）。
- 若改了端口，把 `url` 里的 `23048` 换成实际端口。

### 3. 信任并确认连接

回到连接器列表，找到 `mcp-demo` 这一行，点击「信任」。状态灯变绿即连接成功（红色则检查地址、端口与 JSON 格式）。

### 4. 新建会话使用

新建一个对话（旧会话不会加载新工具），用自然语言描述即可，WorkBuddy 会自动调用三个工具：

> 帮我查一下本地 MySQL 的 play 库有哪些表、字段都是什么

它会先 `save_db_config` 写入连接配置（或直接 `list_db_config` 查已有配置），再 `query_table_ddl` 返回表结构 JSON，AI 会把它整理成易读的表格。

> 提示：使用前请确认本机 MySQL 已启动、配置库 `memo` 已按「三、快速开始」建好表。

### 5. 部署到服务器（供多人使用）

由于只返回结构化数据、不落盘、不产生文件，本服务天然适合部署到服务器，其他人通过模型调用即可查询：

1. 打包并运行：`mvn clean package` 后 `java -jar target/mcpDemo-0.0.1-SNAPSHOT.jar`；
2. 其他人把 MCP 的 `url` 指向 `http://服务器地址:23048/mcp` 即可。

---

## 六、工具调用示例

```text
1. save_db_config
   入参：{"dbName":"本地MySQL","dbUrl":"jdbc:mysql://localhost:3306/play?...","username":"root","password":"123456","dbType":"mysql"}
   返回：保存成功，数据库配置 ID = 1

2. list_db_config
   返回：共 1 条数据库配置：
        id=1 | 名称=本地MySQL | 类型=mysql | url=jdbc:mysql://localhost:3306/play?...

3. query_table_ddl
   入参：{"id":1,"tableNames":["students"]}
   返回：共 1 张表：
        [
          {
            "tableName" : "students",
            "tableComment" : "学生表",
            "columns" : [ {
              "ordinalPosition" : 1,
              "columnName" : "id",
              "typeName" : "INT",
              "columnSize" : 11,
              "decimalDigits" : 0,
              "nullable" : false,
              "columnComment" : "主键ID",
              "defaultValue" : null,
              "primaryKey" : true
            } ]
          }
        ]
```

> 说明：`query_table_ddl` 的 `tableNames` 为空时查询全部表。

---

## 七、标准 MCP 交互模板（核心学习点）

`config/McpServerConfig.java` 是官方 SDK 的**标准四步模板**：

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

关键 API 一览：

| 类 | 作用 |
| --- | --- |
| `McpServer.sync(transport)` | 构建同步 MCP Server |
| `McpSchema.Tool` | 工具元信息（name / description / inputSchema） |
| `McpSchema.CallToolRequest` | 工具调用请求（`arguments()` 取入参） |
| `McpSchema.CallToolResult` | 工具返回结果（`addTextContent` + `isError`） |
| `ServerCapabilities.tools(true)` | 声明服务支持"工具"能力 |

---

## 八、表结构查询实现思路（纯 JDBC）

1. 根据 `id` 从配置库读取连接信息 → 用 `DriverManager.getConnection` 直接连目标库（无需动态 SqlSessionFactory）；
2. 用 JDBC 的 `DatabaseMetaData` 跨数据库读取元数据：
   - `getTables(catalog, schema, pattern, {"TABLE"})` → 表名、表注释（REMARKS）；
   - `getColumns(catalog, schema, table, "%")` → 字段名、类型、长度、是否可空、注释、默认值；
   - `getPrimaryKeys(catalog, schema, table)` → 主键列；
3. 组装成 `TableInfo` / `ColumnInfo` 实体，序列化为 JSON 返回。

MySQL 与 Oracle 差异只在两处，其余走同一条 JDBC 路径：

| 差异点 | MySQL | Oracle |
| --- | --- | --- |
| 表定位 | `catalog = 库名`，`schema = null` | `catalog = null`，`schema = 当前用户` |
| 注释读取 | URL 加 `characterEncoding=utf8&useInformationSchema=true` | 连接属性 `remarksReporting=true` |

新增数据库类型时，只需保证其 JDBC 驱动支持标准 `DatabaseMetaData`，几乎无需额外代码。
