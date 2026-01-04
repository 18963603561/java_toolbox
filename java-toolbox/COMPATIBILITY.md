# 兼容性对齐清单

## Overview

本文档用于跟踪 Java 版与 Go 版 genai-toolbox 的 MCP server 行为对齐情况，作为迁移基线。

- 目标：对齐 Go 版 MCP server 行为（已实现部分）。
- 支持的 MCP 协议版本：2024-11-05、2025-03-26、2025-06-18。
- 支持的传输方式：HTTP、SSE、STDIO。

## Implemented behaviors (Aligned)

### HTTP endpoints

- POST /mcp
- POST /mcp/{toolsetName}
- GET /mcp -> 405（body 固定为："toolbox does not support streaming in streamable HTTP transport"）
- GET /mcp/{toolsetName} -> 405（同上）

### JSON-RPC behaviors

- initialize / tools/list / tools/call
- notification（id 为空或缺失）-> HTTP 202，且无响应体
- batch（JSON 数组）-> -32600 Invalid Request（HTTP 200 + error）
- method not found -> -32601

### Session handling

- 优先 Header：Mcp-Session-Id
- 兼容 query param：sessionId

### SSE transport

- GET /mcp/sse -> event:endpoint 与 event:message
- message 推送为紧凑 JSON 字符串

### STDIO transport

- --stdio -> 按行读取/输出 JSON-RPC

### Tools/config

- ToolRegistry 驱动 tools/list 与 tools/call
- tools.yaml 加载与注册（toolbox.toolsFile）
- env 插值：${ENV} 与 ${ENV:default}

## Known differences / Not yet implemented

- tools.yaml 完整 schema（toolsets/sources/connectors）尚未完全对齐。
- MCP method 集合尚未完全覆盖。
- auth/telemetry 仍为占位或最小实现，未达生产级。
- SSE/HTTP 细节与 Go 行为可能仍有差异（边缘场景）。

## How to verify (copy-paste commands)

1) 运行测试

```sh
mvn -q test
```

2) 启动服务（HTTP + SSE）

```sh
mvn -q spring-boot:run
```

3) MCP 调用示例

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

tools/call：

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

4) SSE 与 sessionId

打开 SSE：

```sh
curl -N http://localhost:8080/mcp/sse
```

从 `event:endpoint` 中取出 `sessionId`，触发 message：

```sh
curl -s "http://localhost:8080/mcp?sessionId=<sessionId>" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":5,"method":"tools/list","params":{}}'
```

或使用 Header：

```sh
curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -H "Mcp-Session-Id: <sessionId>" \
  -d '{"jsonrpc":"2.0","id":5,"method":"tools/list","params":{}}'
```

5) STDIO

```sh
echo "{\"jsonrpc\":\"2.0\",\"id\":6,\"method\":\"tools/list\",\"params\":{}}" | \
  mvn -q spring-boot:run -Dspring-boot.run.arguments=--stdio
```

6) notification 与 batch

notification（id 缺失）-> HTTP 202 且空响应体：

```sh
curl -i http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","params":{}}'
```

batch（数组）-> -32600 Invalid Request：

```sh
curl -s http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '[]'
```

## Platform notes

部分 Windows/JDK 组合下，Mockito 的 Byte Buddy agent 无法自附着（self-attach）。
为避免测试失败，使用 `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`
强制 `mock-maker-subclass`。详情见 `README.md`。
