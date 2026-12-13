---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: Core
description: Feature overview of the http4k-core module, including the Lens system for typesafe HTTP
weight: -1
url: /ecosystem/http4k/reference/core/
---

### Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-core")
}
```

### About

Apart from Kotlin StdLib, the core module has ZERO dependencies and provides the following:

- Immutable versions of the HTTP spec objects (Request, Response, Cookies etc).
- HTTP handler and filter abstractions which models services as simple, composable functions.
- [Lens](https://www.schoolofhaskell.com/school/to-infinity-and-beyond/pick-of-the-week/basic-lensing) mechanism for
  typesafe destructuring and construction of HTTP messages.
- Typesafe Request Context operations using Lenses.
- Abstractions for Servers, Clients, JSON Message formats, Templating, Websockets etc.
- `SunHttp` Ultra-fast single-LOC development server-backend
- Static file-serving capability with **Caching** and **Hot-Reload**
- Single Page App routing for React and co. See [how-to guides](/howto/nestable_routes/) for an example.
- Bundled [WebJars](https://www.webjars.org/) routing - activate in single-LOC. See
  the [how-to guides](/howto/deploy_webjars/) for an example.
- APIs to **record and replay** HTTP traffic to disk or memory

#### HttpHandlers

In http4k, an HTTP service is just a typealias of a simple function:

{{< kotlin file="types.kt" region="handler" >}}

First described in this Twitter paper ["Your Server as a Function"](https://monkey.org/~marius/funsrv.pdf), this
abstraction allows us lots of
flexibility in a language like Kotlin, since the conceptual barrier to service construction is reduced to effectively
nil. Here is the simplest example - note that we don't need any special infrastructure to create an `HttpHandler`,
neither do we
need to launch a real HTTP container to exercise it:

{{< kotlin file="httphandlers.kt" >}}

### Request and Response toString()

The HttpMessages used by http4k toString in the HTTP wire format, which makes it simple to capture and replay HTTP message
streams later.

### CURL format

Creates `curl` command for a given request - this is useful to include in audit logs so exact requests can be replayed
if required:

{{< kotlin file="curl_format.kt" >}}

[http4k]: https://http4k.org
