---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Client"
linkTitle: "Client"
description: "Connect to an MCP server, call its capabilities and get its notifications."
weight: 10
---

http4k has clients that connect to an MCP server over HTTP, SSE, JSON-RPC or WebSockets. A client does the MCP handshake for you. Use it to call the capabilities of the server, and to register for its notifications.

{{< kotlin file="client_example.kt" >}}
