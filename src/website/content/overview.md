---
eyebrow: learn
title: Overview
type: overview
description: Overview of why we created http4k, the problems it solves, and the core concepts
---

http4k is an HTTP toolkit for Kotlin, built from plain functions. Most frameworks bury HTTP under annotations, reflection and a container. http4k starts from one idea instead, and all 200+ modules are built on it. Nothing runs that you can't see. Teams have run it in production since 2017, in applications from small microservices to large distributed systems, and its libraries are downloaded millions of times a month from Maven Central.

### The one idea

The idea comes from the ["Your Server as a Function"](https://monkey.org/~marius/funsrv.pdf) paper, published at Twitter in 2013. It says that every system boundary can be modelled as a function that takes a request and returns a response. We took that general idea and made it specific to HTTP. See the [concepts](/ecosystem/http4k/concepts/http/) pages for more.

The same type, `(Request) -> Response`, models both sides of the wire. Your server is an `HttpHandler`, and so is your HTTP client. So you can swap a real remote call for an in-memory fake without changing your code. The same Filters (logging, metrics, caching, retries) work on both.

Then we used the same model for WebSockets, Server-Sent Events, typesafe messages with Lenses and function-based API clients. The idea at the centre hasn't changed.

### Where it came from

http4k distils decades of using server-side libraries. We took the best ideas we found and made them work together in Kotlin:

- The routing module comes from [UtterlyIdle](https://github.com/bodar/utterlyidle).
- "Server as a Function" and the filter model come from [Finagle](https://twitter.github.io/finagle/).
- The contract module's OpenAPI generator is ported from [Fintrospect](http://fintrospect.github.io), http4k's Scala-based ancestor.

### What we wanted

We built http4k from scratch for Kotlin, against these nine rules. It still follows every one:

1. Built on simple functional concepts, with **immutability** throughout.
1. The same **"Server as a Function"** model for both server and client.
1. Absolutely **no magic**: no reflection and no annotations.
1. **Lightweight**, with minimal dependencies. Beyond the Kotlin StdLib, `http4k-core` has none.
1. **Test-driven**: testable outside any HTTP container, with no custom infrastructure.
1. Starts and stops **quickly**.
1. **Typesafe** HTTP message construction and deconstruction, with Lenses.
1. Deals with contract breaches automatically, to **remove boilerplate**.
1. Generates **OpenAPI documentation** and JSON Schema from typed routes.

### Testing is easy when everything is a function

When your server and your clients are the same kind of function, you can test things that are hard or impossible to test in other HTTP libraries.

You can wire entire suites of services together without HTTP, or start them in containers with a single line of code. Filter chains (called "middleware" or "interceptors" in other frameworks) compose into reusable stacks for both servers and clients.

Because a client is a function, you can write a Fake server for any HTTP contract. With CDC suites, you can test microservices end to end, outside-in, with [GOOS](http://www.growing-object-oriented-software.com/)-style acceptance tests.

You can also model questions such as "what if this dependency takes more than 5 seconds, every time?". You can't answer that if you fake your dependencies inside the HTTP boundary.
