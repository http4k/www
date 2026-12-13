---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Static assets"
linkTitle: "Static assets"
description: "Serve static files from the classpath or from a directory with hot reloading."
weight: 5
---

To serve static assets, bind a path to a `static` block, as below. Give the block a `ResourceLoader`: `Classpath`, or `Directory` for hot reloading. The `ResourceLoader` companion object has both. Use `Directory` during development, and `Classpath` to serve assets from an UberJar in production. A "devmode" flag, set when you construct your app, usually chooses between them.

**Note:** do not set the `Classpath` to the root. If you do, it serves everything on your classpath, including Java class files.

{{< kotlin file="static_assets.kt" >}}
