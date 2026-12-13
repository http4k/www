---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Filters"
linkTitle: "Filters"
description: "Add processing to requests and responses, and compose filters into stacks you can reuse."
weight: 2
---

A filter adds processing to a request or a response. In http4k, a filter is:

{{< kotlin file="types.kt" region="filter" >}}

Filters compose with `then()` into stacks of behaviour, which you can put in front of any `HttpHandler`. This example adds Basic Auth and latency reports to a service:

{{< kotlin file="filters.kt" >}}

The `http4k-core` module has filters for server and client `HttpHandlers`. They cover:

- Request tracing headers (x-b3-traceid etc)
- Basic Auth
- Cache Control
- CORS
- Cookie handling
- Compression and decompression
- Cross-cutting concerns such as logging and exception handling
- Debugging requests and responses

The `org.http4k.filter` package has the full list.

## Compression

From version 6.64.0.0, the `Compression` and `Decompression` filters agree a content encoding with the other side, through the `accept-encoding` and `content-encoding` headers. They choose from the `ContentEncoding`s you give them, in your order of preference. `http4k-core` has `ContentEncoding.Gzip()` and `ContentEncoding.Deflate()`. The [http4k-compression](/ecosystem/http4k/reference/compression/) module has Brotli and Zstandard.

- On a server, `ServerFilters.Compression` decompresses requests and compresses responses. To limit which responses it compresses, use `shouldCompress`, for example with `compressibleContentTypes(...)`.
- On a client, `ClientFilters.Compression` compresses requests and decompresses responses. `ClientFilters.Decompression` only decompresses responses.

`maxDecompressedSize` sets the largest size that decompression can make.

{{< kotlin file="compression.kt" >}}

## Testing

{{< kotlin file="FilterTest.kt" >}}
