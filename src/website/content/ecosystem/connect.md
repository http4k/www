---
title: http4k Connect
description: About the http4k Connect ecosystem.
ecosystem: http4k Connect
type: ecosystem
weight: 3
image: "/images/logo-connect.png"
---

http4k Connect is a lightweight toolkit of API clients for popular cloud services and AI backends, with
[http4k](https://http4k.org)-compatible APIs and Fakes for local testing. It's built on a variation of the
[Server as a Function](https://monkey.org/~marius/funsrv.pdf) model and the `HttpHandler` interface from
[http4k Core](https://http4k.org/ecosystem/http4k/), so you can:

1. Use the same model and APIs as the rest of http4k.
1. Plug everything together in memory.
1. Have access to the underlying HTTP clients (and hence add metrics or logging).
1. Run stateful Fake implementations of 3rd party systems locally or in test environments.

Although centered around usage in http4k-based projects, http4k-connect does not require this and the libraries are
usable from any JVM application.

## Rationale

Many API client libraries pull in heavy dependencies and features you don't need, which can make your binary much
bigger. http4k Connect reimagines each client as a single lightweight class that covers the standard use cases. When
you need more, you can extend it or remix it.

## Installation

```kotlin
dependencies {
    // install the platform...
    {{< http4k_bom >}}

    // ...then choose an API Client
    implementation("org.http4k:http4k-connect-amazon-s3")

    // ...and a storage backend (optional)
    implementation("org.http4k:http4k-connect-storage-redis")

    // ...a fake for testing (optional)
    testImplementation("org.http4k:http4k-connect-amazon-s3-fake")
}
```
