---
sitemap:
    disable: true
title: "http4k Postbox"
tagline: "Reliable, distributed transaction processing"
layout: "product"
type: "product"
subdomain: postbox
tier: pro
description: "Build reliable, distributed transaction processing systems using the http4k Transactional Outbox pattern"
docs_link: https://http4k.org/ecosystem/pro/reference/postbox/
cta_label: "Read the docs"
ee_included: "Reliable, asynchronous HTTP processing for your services - transactional outbox and inbox patterns backed by database transactions, retries, and in-memory testability."
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/pro/reference/postbox/
    -   name: http4k Pro
        title: http4k Pro
        url: https://http4k.org/pro
    -   name: http4k Enterprise Edition
        title: http4k Enterprise Edition
        url: https://http4k.org/enterprise
features:
    - title: Async<br>processing
      icon: testability
      colour: indigo
      description: "Process **HTTP requests asynchronously** using the [Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) pattern - store-and-forward with **database-backed reliability**."
    - title: Built with<br>testing in mind
      icon: supportive
      colour: violet
      description: "The same **level of testability** as the rest of your http4k application, with **in-memory implementations** and plain `HttpHandler` composition."
    - title: Handle inbound<br> and outbound requests
      icon: footprint
      colour: pink
      description: "Use the same mechanism for **outgoing messages** (outbox) or **incoming work** (inbox) - swap your client or handler for a `PostboxHandlers` interceptor."
    - title: Out-of-the-box<br> resilience
      icon: support
      colour: blue
      description: "**Database transactions**, **retries with incremental backoff**, and a **claim-lease** model so concurrent processors never double-handle work."
code_steps_title: "Getting started with Postbox"
code_steps:
    -   title: "Create the storage"
        description: "Create the schema with **`JdbcPostboxSchema.create`**, and wrap the data source in a **`PostboxTransactor`**."
        file: "Storage.kt"
        code: "step1.kt"
    -   title: "Intercept requests"
        description: "Replace your HTTP client with a **`PostboxHandlers` interceptor**. Requests are stored **transactionally**, and the caller gets `202 Accepted`."
        file: "Outbox.kt"
        code: "step2.kt"
    -   title: "Process in the background"
        description: "Run **`ScheduledPostboxProcessing`** to **claim** pending requests, send them with your `HttpHandler`, and store the responses."
        file: "Processing.kt"
        code: "step3.kt"
    -   title: "Serve the responses"
        description: "Serve the stored responses with the Postbox **status handler** - now or later, with **idempotent** retries."
        file: "Status.kt"
        code: "step4.kt"
pricing_table:
    id: prctbl_1UE8XuG47sNzv4yXUkK4Nmv7
    key: pk_live_51QVe22G47sNzv4yXpAdUo8zZKsS97wLXlkTOBr6WILnYRIm3UYQ1WhMwz3azZMoTRnUzOwebV1m5E4FDicDtGUaG001uo16uL0
---
