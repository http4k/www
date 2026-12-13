---
type: faq
eyebrow: faq
title: The questions we get asked most.
description: Straight answers about the toolkit, its API and the ecosystem. Can't find yours? The Kotlin Slack and our inbox are both open.
faq:
  - category: General
    items:
      - q: Is http4k a library or a framework?
        a: |
          Neither! It's a **toolkit** for building HTTP applications. It has many of the features of a framework, but it doesn't make design decisions for you. We use http4k for applications large and small, without a DI framework.
      - q: What kind of systems run on http4k?
        a: |
          Mission-critical ones. http4k powers digital banks, financial risk systems and high-traffic platforms in production across many industries, and has done for years. The biggest known deployment serves the global site traffic (rank ~700 globally) for a large academic publisher. http4k libraries are downloaded millions of times a month from Maven Central, and http4k is on the [Thoughtworks Tech Radar](https://www.thoughtworks.com/radar/languages-and-frameworks/http4k).

          If you're running http4k in production and would like to be listed on the site as an adopter, please get in touch.
      - q: Does http4k support an Async model? I need webscale!
        a: |
          http4k uses Project Loom's virtual threads on the JVM, so you get the benefits of an async model without `suspend` in the API. We chose this on purpose: with Loom, http4k doesn't need direct coroutine support. For scale, see the answer above about production use, or check the [benchmark results](/performance/) to see how http4k compares to other JVM-based sync and async web libraries.
  - category: API
    items:
      - q: "I'm attempting to build HTTP messages using the API, but changes don't affect the object (e.g. calling `request.body(\"hello\")`)?"
        a: |
          http4k HTTP message objects are *immutable*, so you need to chain or reassign the value from the method call to get the updated version.
      - q: Where are all the useful Filters defined?
        a: |
          Filters are in the `org.http4k.filter` package, as methods on a singleton `object` named for their use:

          - `org.http4k.filter.CachingFilters.Request` & `org.http4k.filter.CachingFilters.Response`
          - `org.http4k.filter.ClientFilters`
          - `org.http4k.filter.DebuggingFilters`
          - `org.http4k.filter.RequestFilters`
          - `org.http4k.filter.ResponseFilters`
          - `org.http4k.filter.ServerFilters`
          - `org.http4k.filter.TrafficFilters`
  - category: Lenses & Auto-Marshalling
    items:
      - q: I am having a problem with the usage of Moshi, Jackson or GSON for auto marshalling
        a: |
          Please see the [custom FAQ](/ecosystem/http4k/reference/format/json/) for JSON handling questions.
      - q: My application uses Lenses, but when they fail I get an HTTP 500 instead of the promised 400.
        a: |
          You forgot to add the `ServerFilters.CatchLensFailure` filter to your Server stack.
  - category: OpenAPI Contracts
    items:
      - q: When I use binary uploads, my OpenAPI endpoint receives no data.
        a: |
          With binary attachments, you need to ensure that the pre-flight validation does not eat the stream. You can do this by instructing http4k to ignore the incoming body for validation purposes - set `preFlightExtraction = PreFlightExtraction.IgnoreBody` in the route's `meta` block.
  - category: Serverless
    items:
      - q: When using AWS Lambda, I get a "method is invalid" error when testing my lambda.
        a: |
          AWS Lambda HTTP functions have two payload formats, v1 and v2. http4k supports both, but we recommend v2 because its JSON format is better. To fix the error, make sure your Lambda's payload version matches the AWS adapter class you use (v1 or v2).
---
