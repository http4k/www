---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Servers"
linkTitle: "Servers"
description: "Run your capabilities as an MCP server, serverless function or other transport."
weight: 9
---

A server combines the MCP protocol, a set of capabilities, optional security, and a server or serverless backend. Any http4k server backend that supports SSE can run it (see [servers](/ecosystem/http4k/reference/servers)).

{{< kotlin file="server_streaming_example.kt" >}}

A backend without SSE support can serve the same capabilities as plain request and response, over JSON:

{{< kotlin file="server_nonstreaming_example.kt" >}}

## Configuration

You can configure these features of the server. The main SDK is simple to use, so for some of them you must go down one level:

- Security: Basic, Bearer, API key, OAuth that the server discovers ([specification](https://modelcontextprotocol.info/specification/draft/basic/authorization)), or your own.
- Session validation, with `SessionProvider`: make sure that the client is authenticated to read the contents of the session.
- Event store, with `SessionEventStore`: store MCP event streams, and resume them with the SSE `Last-Event-ID` header.
- Event tracking, with `SessionEventTracking`: give each event a unique ID, to track the progress of the event stream.
- Origin validation, with `Filter` and `SseFilter`: allow only the origins that you set, to stop DNS rebinding attacks.

## DNS rebinding attacks

An MCP server that uses HTTP streaming or SSE must validate the `Origin` header. Without this, a DNS rebinding attack can let a malicious website talk to your server: the attacker changes the IP address after the first DNS lookup, and can get past the same-origin policy. To validate the origin, attach an HTTP `Filter` and an `SseFilter` to the `PolyHandler` that the `mcpXXX()` call returns.

The SDK has filters that do this:

{{< kotlin file="securing_against_sse_rebind.kt" >}}

## Serverless

You can bind MCP capabilities to [http4k Serverless](/ecosystem/http4k/reference/serverless) functions. Use the HTTP protocol in non-streaming mode, which is a plain `HttpHandler`.

{{< kotlin file="serverless_example.kt" >}}

## Other transports

http4k MCP also supports the WebSocket and JSON-RPC transports.

### WebSocket server

{{< kotlin file="websocket_server_example.kt" >}}

### JSON-RPC server

{{< kotlin file="jsonrpc_server_example.kt" >}}
