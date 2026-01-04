# Java Toolbox

Java 版 genai-toolbox（MCP server for tools）。当前提供最小可用的 HTTP/SSE/STDIO 入口与基础 MCP 路由，便于后续迭代。

## 构建与测试

```sh
mvn test
mvn package
```

## 运行方式

### 1) HTTP

```sh
mvn spring-boot:run
```

### 2) SSE

先启动 HTTP，再建立 SSE 连接：

```sh
curl -N http://localhost:8080/mcp/sse
```

SSE 事件说明：

- `event:endpoint`：返回带 `sessionId` 的 MCP HTTP 入口
- `event:message`：返回 MCP 响应 JSON（单行）

### 3) STDIO

STDIO 模式会关闭 Web 服务器，仅通过标准输入/输出处理 JSON-RPC：

```sh
echo "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\",\"params\":{}}" | \
  mvn spring-boot:run -Dspring-boot.run.arguments=--stdio
```

## MCP 调用示例

initialize：

```sh
curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}'
```

tools/list：

```sh
curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}'
```

tools/call（echo）：

```sh
curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"echo","arguments":{"text":"hello"}}}'
```

/mcp/{toolsetName}：

```sh
curl -s http://localhost:8080/mcp/default \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":4,"method":"tools/list","params":{}}'
```

## sessionId 说明

- 优先读取 Header：`Mcp-Session-Id`
- 兼容 query param：`sessionId`

示例：

```sh
curl -s "http://localhost:8080/mcp?sessionId=<sessionId>" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":5,"method":"tools/list","params":{}}'

curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -H "Mcp-Session-Id: <sessionId>" \
  -d '{"jsonrpc":"2.0","id":5,"method":"tools/list","params":{}}'
```

## tools.yaml 配置

`application.yml` 默认：

```yaml
toolbox:
  toolsFile: "./tools.yaml"
```

`tools.yaml` 示例（支持 `${ENV}` 和 `${ENV:default}` 插值）。当前仅解析 `name`/`description`，插值规则会沿用到后续扩展字段：

```yaml
tools:
  - name: echo
    description: "Echo input (token=${TOKEN:default})"
  - name: version
    description: "Show version ${APP_VERSION:0.1.0}"
```
PostgreSQL 示例（用于展示插值，后续扩展字段会复用同一规则）：

```yaml
tools:
  - name: pg.query
    description: "Query PostgreSQL at ${PG_HOST:localhost}:${PG_PORT:5432}/${PG_DATABASE:app}"
    config:
      driver: "postgresql"
      host: "${PG_HOST:localhost}"
      port: "${PG_PORT:5432}"
      database: "${PG_DATABASE:app}"
      username: "${PG_USER:postgres}"
      password: "${PG_PASSWORD:postgres}"
      sslmode: "${PG_SSLMODE:disable}"
```

## Windows/JDK 下 Mockito attach 限制说明

部分 Windows/JDK 组合下，Mockito 的 Byte Buddy agent 无法自附着（self-attach），会导致测试报错 `Could not self-attach to current VM`。
为避免该问题，测试资源中显式指定 `mock-maker-subclass`：

- `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`

若你的环境支持 Byte Buddy 正常 attach（例如 Linux 或新版 JDK），可尝试移除此文件；
如果测试出现 self-attach 错误，请保留该文件。

