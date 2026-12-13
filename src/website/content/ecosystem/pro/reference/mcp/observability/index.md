---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Observability"
linkTitle: "Observability"
description: "Trace MCP calls with OpenTelemetry, and choose what each span records."
weight: 14
---

`McpFilters.OpenTelemetryTracing` adds OpenTelemetry tracing to an MCP server. Span names follow the [OTel semantic conventions](https://opentelemetry.io/docs/specs/semconv/gen-ai/mcp/):

- `tools/call show_ui`: the method and the tool name
- `prompts/get my-prompt`: the method and the prompt name
- `resources/read`: the method only, because URIs have high cardinality
- `tools/list`, `prompts/list`: the method only

## Default span modifiers

These modifiers are in `defaultMcpOtelSpanModifiers`, and are on by default:

| Modifier | Attributes Set |
|----------|---------------|
| `CallToolSpanModifiers` | `gen_ai.tool.name`, `gen_ai.operation.name` |
| `GetPromptSpanModifiers` | `gen_ai.prompt.name`, `gen_ai.operation.name` |
| `ReadResourceSpanModifiers` | `mcp.resource.uri`, `gen_ai.operation.name` |
| `CompletionSpanModifiers` | `mcp.completion.ref`, `gen_ai.operation.name` |

## Detail span modifiers

These modifiers record the MCP request arguments and response payloads as span attributes. The payloads can contain sensitive data, so you must add these modifiers yourself:

{{< kotlin file="example_detail_modifiers.kt" >}}

| Modifier | Request Attribute | Response Attribute |
|----------|------------------|-------------------|
| `CallToolDetailSpanModifiers` | `gen_ai.tool.call.arguments` | `gen_ai.tool.call.result` |
| `GetPromptDetailSpanModifiers` | `gen_ai.prompt.arguments` | `gen_ai.prompt.result` |
| `CompletionDetailSpanModifiers` | `gen_ai.completion.arguments` | `gen_ai.completion.result` |
