---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Websockets"
linkTitle: "Websockets"
description: "Route, serve and test typesafe websockets with the same model as HTTP endpoints."
weight: 7
---

http4k models websockets in the same way as HTTP endpoints. They are simple to write and to test, and they get typesafety from lenses. Websocket communication has three main concepts:

1. `WsHandler`, a typealias: `WsHandler = (Request) -> WsResponse`. It matches an HTTP request to a websocket.
1. `WsConsumer`, a typealias: `WsConsumer = (WebSocket) -> Unit`. http4k calls it when a websocket connects, so that your code can react to events from that websocket.
1. `WsMessage`, a message that a websocket sends or receives. It can use the Lens API for typesafety, as other http4k entities do. Like the http4k HTTP messages, a `WsMessage` is an immutable data class.

Websocket routing has an API that is like the HTTP routing API. When you construct a websocket, the dynamic parts of the upgrade request are available:

{{< kotlin file="websocket_example.kt" >}}

## Serving

Combine a `WsHandler` with an `HttpHandler` into a `PolyHandler` with the `poly()` DSL. Then mount it in a supported backend server with `asServer()`:

{{< kotlin file="websocket_poly.kt" >}}

## Testing

You can also convert a `WsHandler` to a synchronous `WsClient`. Tests then run fully offline, and they are very fast:

{{< kotlin file="websocket_testing.kt" >}}
