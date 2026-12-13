---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Single page apps"
linkTitle: "Single page apps"
description: "Serve a single page app, such as a React app, next to your API routes."
weight: 6
---

To serve a single page app, add `singlePageApp()` to your routes, as below. By default, it serves files from the `/public` package.

{{< kotlin file="single_page_app.kt" >}}
