---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Tools"
linkTitle: "Tools"
description: "Let an MCP client call your code, with typed arguments and outputs."
weight: 2
---

A tool lets an MCP client, such as an LLM, call your code: for example, to call an API. A tool is a function, `typealias ToolHandler = (ToolRequest) -> ToolResponse`, that you can wrap in a `ToolFilter`. You bind it to a tool definition, which uses the http4k Lens system to describe its arguments and outputs:

{{< kotlin file="simple_tool_example.kt" >}}

## Complex arguments

A tool can also take complex arguments in the request, and return complex outputs in the response (the MCP draft adds complex outputs). Use the `auto()` extension function, and pass it an example instance of the argument. The SDK makes the JSON schema from that example.

`auto()` needs the Kotlin Reflection JAR on the classpath. To work without reflection, supply your own instance of `ConfigurableMcpJson`, which uses Moshi. For this case, we recommend the [Kotshi](https://github.com/ansman/kotshi) compiler plugin to make the adapters.

{{< kotlin file="auto_tool_example.kt" >}}

## Argument types

`Tool.Arg` has a type-safe builder for each common argument type:

| Type | Builder | Description |
|------|---------|-------------|
| `String` | `Tool.Arg.string()` | Basic string |
| `String` | `Tool.Arg.nonEmptyString()` | Non-empty string |
| `String` | `Tool.Arg.nonBlankString()` | Non-blank string |
| `Boolean` | `Tool.Arg.boolean()` | Boolean |
| `Int` | `Tool.Arg.int()` | Integer |
| `Long` | `Tool.Arg.long()` | Long integer |
| `Double` | `Tool.Arg.double()` | Floating point |
| `Float` | `Tool.Arg.float()` | Float |
| `UUID` | `Tool.Arg.uuid()` | UUID |
| `URI` | `Tool.Arg.uri()` | URI |
| `Instant` | `Tool.Arg.instant()` | Timestamp |
| `Duration` | `Tool.Arg.duration()` | Duration |
| `Period` | `Tool.Arg.period()` | Period |
| `LocalDate` | `Tool.Arg.localDate()` | Date (ISO format) |
| `LocalTime` | `Tool.Arg.localTime()` | Time |
| `ZonedDateTime` | `Tool.Arg.zonedDateTime()` | Zoned datetime |
| `OffsetDateTime` | `Tool.Arg.offsetDateTime()` | Offset datetime |
| `YearMonth` | `Tool.Arg.yearMonth()` | Year-month |
| `ZoneId` | `Tool.Arg.zoneId()` | Timezone |
| `Locale` | `Tool.Arg.locale()` | Locale |
| `Enum<T>` | `Tool.Arg.enum<T>()` | Enum values |
| `Value<T>` | `Tool.Arg.value(factory)` | values4k types |
| `Regex` | `Tool.Arg.regexObject()` | Regex pattern |
| `Base64` | `Tool.Arg.base64()` | Base64 encoded |
