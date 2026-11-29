---
sitemap:
    disable: true
title : "http4k Connect"
type: "product"
subdomain: connect
layout: "product"
tier: community
tagline: Functional, modular and testable API Clients 
description: http4k Connect is a lightweight API Client toolkit which includes libraries for connecting to popular third-party cloud services and AI backends
docs_link: https://http4k.org/ecosystem/connect/
pre_features_partial: product/connect_integrations.html
post_how_tos_partial: product/connect_examples.html
features:
    - title: Tiny<br> footprint
      icon: testability
      colour: pink
      description: In true http4k-style, Connect clients rely on minimal dependencies and zero reflection, perfect for lightweight and security-conscious applications.
    - title: Total<br> modularisation
      icon: supportive
      colour: violet
      description: Extension of the clients is as simple as combining function calls or implementing a single data class with just 2 simple methods.
    - title: Kotlin-<br>centric
      icon: footprint
      colour: indigo
      description: Every API Client leverages Result types and is exception-safe, so you can finally code like it's Kotlin that you're writing!
    - title: Battle-tested<br> in the wild
      icon: support
      colour: blue
      description: Connect API Clients have been used to build high volume applications in Banking, Publishing, eCommerce & Government projects.
    - title: First class<br> testability
      icon: footprint
      colour: green
      description: Most API Clients come with an in-memory cloud-service fake which can be used for lightning fast test suites or spun up as a server.<br><br>All fakes are chaos-enabled, so you can test what happens to your code in failure scenarios.
    - title: Total<br> control
      icon: support
      colour: yellow
      description: Most API Client libraries hide their HTTP client from you, stopping you from implementing observability or customisation.<br><br>Connect allows any http4k client module to be plugged in, so you can leverage the full power of http4k
    - title: Ultimate<br> type safety
      icon: supportive
      colour: orange
      description: API Clients leverage TinyTypes to provide typesafe coding and automatic serialisation.<br><br>Stop relying on unsafe, stringly-typed APIs.
    - title: Simple Key/value<br> storage
      icon: testability
      colour: red
      description: Ships with a storage abstraction for simple key-value storage, and adapters for popular backends.<br><br>Plugin in-memory, S3, JDBC or Redis with a single line of code!
code_steps_title: "Use, extend or build API clients"
code_step_groups:
    -   title: "Use and extend the built-in API clients..."
        steps:
            -   title: "Use a client"
                description: "Create the API client and call it. Inject your own HTTP client for **observability**."
                file: "ListBuckets.kt"
                code: "step1.kt"
            -   title: "Add an action"
                description: "Is your API action not supported? No problem - write your own as an **extension**."
                file: "InvertBucket.kt"
                code: "step2.kt"
    -   title: "... or build your own API client in four steps"
        steps:
            -   title: "Define an action"
                description: "An **API Action** is an interface with functions that marshal the contents of HTTP messages."
                file: "APIAction.kt"
                code: "step3.kt"
            -   title: "Write the client"
                description: "An **API Client** is a class with a single function. It handles the transport for the remote API."
                file: "API.kt"
                code: "step4.kt"
            -   title: "Implement actions"
                description: "Implement each action with **a single class** and an **extension function**. Compose calls together without bloating your API Client."
                file: "Reverse.kt"
                code: "step5.kt"
            -   title: "Call it"
                description: "**Create the API Client** with an HTTP client, and call it as normal. Failures are trapped in the returned Result."
                file: "Usage.kt"
                code: "step6.kt"
---
