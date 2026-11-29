---
sitemap:
    disable: true
title: "http4k A2A (Agent2Agent Protocol)"
tagline: "Interoperable agents, testable by design"
layout: "product"
type: "product"
subdomain: a2a
tier: pro
description: Full A2A protocol support for building interoperable multi-agent systems. JSON-RPC and REST bindings, Agent Cards, Tasks, Streaming, Multi-tenancy - all testable, all type-safe.
docs_link: https://http4k.org/ecosystem/pro/reference/a2a/
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/ai/reference/a2a/
    -   name: pricing
        title: Pricing
        url: "#pricing"
    -   name: http4k Pro
        title: http4k Pro
        url: https://http4k.org/pro
    -   name: http4k Enterprise Edition
        title: http4k Enterprise Edition
        url: https://http4k.org/enterprise
features:
    - title: Complete<br>Protocol
      icon: testability
      colour: blue
      description: "Full **A2A spec** support with both **JSON-RPC** and **REST** protocol bindings. **Agent Cards**, **Tasks**, **Messages**, **Artifacts**, **Streaming**, **Push Notifications**, and **multi-turn conversations** - all from a single server definition."
    - title: Agent<br>Connectivity
      icon: supportive
      colour: red
      description: "Type-safe **A2A clients** for both **JSON-RPC** and **REST** bindings. Plug your agent straight into **Claude Desktop**, **Cursor**, or any MCP client via the provided bridge."
    - title: Testable<br>Design
      icon: footprint
      colour: green
      description: "**Pure functions**, no side effects. Test agent interactions fully **in-memory** - no network, no ports, no flaky CI."
    - title: Agent<br>Discovery
      icon: support
      colour: violet
      description: "**Agent Cards** for capability advertisement and discovery. **Extended Agent Cards** for authenticated access. Publish **skills**, **security schemes**, and **JWS signatures** for card integrity."
    - title: Task<br>Lifecycle
      icon: support
      colour: orange
      description: "Full task state management with **pagination** and **filtering**. **Push notifications** via webhooks for status changes. Long-running agent collaboration built in."
    - title: Streaming
      icon: footprint
      colour: pink
      description: "Real-time **SSE streaming** for large outputs and continuous updates. **Subscribe to task updates** for live status changes. Progressive results without polling."
    - title: Multi-tenancy
      icon: supportive
      colour: indigo
      description: "First-class **tenant isolation** across tasks, storage, and routing. Build **multi-tenant agent platforms** with tenant-scoped **task storage** and **protocol endpoints**."
    - title: Wiretap<br>Integration
      icon: testability
      colour: cyan
      description: "Built-in **Wiretap** support for A2A servers. **Intercept** JUnit extension. **Wiretap Console** for live **traffic monitoring** and **OpenTelemetry tracing** across agent interactions."
code_steps_title: "Getting started with Agent2Agent"
code_steps:
    -   title: "Describe your agent"
        description: "Define what your agent can do with **type-safe Agent Cards** and **Skills**."
        file: "AgentCard.kt"
        code: "step1.kt"
    -   title: "Handle messages"
        description: "Handle tasks and messages with **pure**, **testable** functions."
        file: "MessageHandler.kt"
        code: "step2.kt"
    -   title: "Test it in memory"
        description: "Talk to your agent **in memory** - no server, no ports, no flaky CI."
        file: "AgentTest.kt"
        code: "step3.kt"
        status: "&#8644; No server, no ports"
    -   title: "Talk to other agents"
        description: "Connect to other agents with the **pure Kotlin A2A Client**."
        file: "Client.kt"
        code: "step4.kt"
pricing_table:
    id: prctbl_1TTTrDG47sNzv4yXHvLYP1Yr
    key: pk_live_51QVe22G47sNzv4yXpAdUo8zZKsS97wLXlkTOBr6WILnYRIm3UYQ1WhMwz3azZMoTRnUzOwebV1m5E4FDicDtGUaG001uo16uL0
---
