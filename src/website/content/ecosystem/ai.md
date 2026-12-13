---
title: http4k AI
description: About the http4k AI ecosystem.
ecosystem: http4k AI
type: ecosystem
weight: 2
image : "/images/logo-ai.png"
---

http4k AI is a lightweight toolkit for connecting to LLM providers and AI services through [http4k](https://http4k.org)-compatible APIs. Every adapter comes with a Fake for deterministic testing. Like the rest of http4k, it's built on the [Server as a Function](https://monkey.org/~marius/funsrv.pdf) model and the `HttpHandler` interface from [http4k Core](https://http4k.org/ecosystem/http4k/), so you can:

1. Build AI applications with the same functional patterns as the rest of http4k.
2. Test AI integrations completely offline with predictable, deterministic behavior.
3. Access underlying HTTP clients for observability, metrics, and debugging.
4. Run Fake AI services locally, with no external dependencies and no API bills.
5. Switch providers easily, because the interfaces are consistent.

Although designed for http4k-based projects, http4k-ai libraries are usable from any JVM application.

## Rationale
Most AI integration libraries are heavy, opinionated frameworks. They hide the HTTP and make you call the real API in your tests, so the tests are unpredictable and the token bill keeps growing. http4k AI is a lightweight alternative.

## Installation
```kotlin
dependencies {
    // install the platform...
    {{< http4k_bom >}}

    // ...then choose an AI provider
    implementation("org.http4k:http4k-ai-openai")

    // ...a fake for testing (essential)
    testImplementation("org.http4k:http4k-ai-openai-fake")
}
