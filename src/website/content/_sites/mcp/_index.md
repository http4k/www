---
sitemap:
    disable: true
title: "http4k MCP (Model Context Protocol)"
tagline: Marry the power of MCP with the simplicity of http4k
layout: "product"
type: "product"
subdomain: mcp
cta_image: http4k-mcp.webp
tier: pro
description: Build secure MCP-compliant servers to integrate Large Language Models with your data and tools using familiar http4k patterns
docs_link: https://http4k.org/ecosystem/pro/reference/mcp/
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/pro/reference/mcp/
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
      description: "**MCP 2025-11-25 + Draft** protocols with **OAuth & Resource Metadata**, passing **MCP conformance tests**. Full support for **Tools**, **Prompts**, **Resources**, **Tasks**, **Sampling**, **Elicitation**, and more."
    - title: Testable<br>Design
      icon: supportive
      colour: green
      description: "**Pure functions**, no side effects. Test Tools, Resources, and MCP Apps fully **in-memory** - no network, no ports, no flaky CI."
    - title: Type-safe<br>Tooling
      icon: footprint
      colour: indigo
      description: "http4k's powerful Lens system for **type-safe tool definitions** and capability bindings with **compile-time safety**."
    - title: MCP<br>Apps
      icon: support
      colour: violet
      description: "**Server-rendered UI components** with the **MCP Apps** protocol. Dashboards, forms, and visualizations directly in MCP clients. Fully **testable**."
    - title: Built-in<br>Observability
      icon: footprint
      colour: orange
      description: "**OpenTelemetry MCP Semantic Conventions** support. Plug into Jaeger, Honeycomb, Datadog - with zero custom instrumentation."
    - title: Machine<br>Payments
      icon: support
      colour: pink
      description: "Payment-gated MCP tools and resources with **x402** and **Machine Payments Protocol (MPP)**. Protocol-level and tool-level payment filters for automated machine-to-machine commerce."
    - title: Flexible<br>Transport
      icon: supportive
      colour: cyan
      description: "**HTTP Streaming**, SSE, WebSocket, JSON-RPC, and Standard IO transports. Stateful or stateless protocols for desktop and web clients."
    - title: Agent<br>Connectivity
      icon: testability
      colour: red
      description: "Build your own **AI agents** with pure Kotlin MCP protocol clients. Plug any **A2A agent** straight into **Claude Desktop**, **Cursor**, or any MCP client via the provided bridge."
code_steps_title: "Getting started with MCP"
code_steps_cta: "Ready to build? Start experimenting with MCP Servers and Apps at the [http4k toolbox](https://toolbox.http4k.org)"
code_steps:
    -   title: "Define a tool"
        description: "Define **typesafe** MCP tools and capabilities with **simple**, **testable** functions."
        file: "WeatherTool.kt"
        code: "step1.kt"
    -   title: "Serve it"
        description: "Compose capabilities into a **lightweight** server, with **security** built in."
        file: "McpServer.kt"
        code: "step2.kt"
    -   title: "Use it from Claude"
        description: "Connect your MCP Server or MCP App to **Claude Desktop** as a standard MCP connector."
        image: "mcp_app.webp"
        frame: "none"
        alt: "Using Claude with an MCP server"
    -   title: "Call it from code"
        description: "Call your MCP server from other agents with the **pure Kotlin MCP Client**."
        file: "McpClient.kt"
        code: "step4.kt"
pricing_table:
    id: prctbl_1TDPvYG47sNzv4yXs9cSnAlN
    key: pk_live_51QVe22G47sNzv4yXpAdUo8zZKsS97wLXlkTOBr6WILnYRIm3UYQ1WhMwz3azZMoTRnUzOwebV1m5E4FDicDtGUaG001uo16uL0
---
