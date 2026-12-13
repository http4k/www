---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Routing"
linkTitle: "Routing"
description: "Bind paths to handlers with routers that nest to any depth."
weight: 3
---

Make a router with `routes()`. It binds a static or dynamic path to an `HttpHandler`, or to another router. Routers nest to any depth. http4k looks for a matching route depth-first, and returns a 404 when no route matches:

{{< kotlin file="routing.kt" >}}

The `http4k-api-openapi` module has a more typesafe form of routing. It also generates live documentation in OpenApi format at runtime.

## Testing

{{< kotlin file="RoutingTest.kt" >}}
