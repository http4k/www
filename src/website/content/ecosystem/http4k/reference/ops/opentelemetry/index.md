---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Ops: OpenTelemetry"
linkTitle: "OpenTelemetry"
aliases:
  - /ecosystem/http4k/reference/opentelemetry/
description: Feature overview of the http4k-ops-http4k-opentelemetry module
---


### Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-ops-opentelemetry")
}
```

### About

This module provides configurable Filters to provide distributed tracing and metrics for http4k apps, plugging into the awesome [OpenTelemetry](https://opentelemetry.io/) APIs.

`OpenTelemetry is a collection of tools, APIs, and SDKs. You use it to instrument, generate, collect, and export telemetry data (metrics, logs, and traces) for analysis in order to understand your software's performance and behavior.`

### Tracing 

OpenTelemetry provides a pluggable interface for tracing propagation, so you can easily switch between different implementations such as AWS X-Ray, B3 and Jaeger etc.

Note that the `SdkTracerProvider` must have at least one span processor registered. Without one (including when no tracer provider is set at all), OpenTelemetry returns no-op tracers and the tracing filters will silently produce no spans.

{{< kotlin file="example_tracing.kt" >}}

### Metrics 

Both Server and Client filters are available for recording request counts and latency, optionally overriding values for the metric names, descriptions and request identification.

{{< kotlin file="example_metrics.kt" >}}

### SSE and PolyHandler metrics

The same request counts and latency are available for Server-Sent Events. A stream is counted when it connects, and it is timed from connect to close.

- `ServerFilters.OpenTelemetrySseMetrics` gives `RequestCounter()` and `RequestTimer()` as `SseFilter`s for an SSE handler.
- `PolyFilters.OpenTelemetryMetrics` gives `RequestCounter()` and `RequestTimer()` as `PolyFilter`s. They record the HTTP requests and the SSE streams of a `PolyHandler` under the same metric names.

{{< kotlin file="example_poly_metrics.kt" >}}
