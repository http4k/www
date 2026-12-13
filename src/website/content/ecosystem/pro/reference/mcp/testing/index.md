---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Testing"
linkTitle: "Testing"
description: "Test an MCP server in memory, or over HTTP."
weight: 12
---

`testMcpClient()` on any `PolyHandler` gives you an MCP client that runs in memory. Your tests do not go over the network.

{{< kotlin file="testing_example.kt" >}}

For more control, use `McpClientFactory`. It has two modes:

- `McpClientFactory.Test(polyHandler)` is an in-memory client, for unit tests.
- `McpClientFactory.Http(serverUri)` is an HTTP client, for integration tests.
