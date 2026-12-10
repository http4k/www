---
sitemap:
    disable: true
title: "http4k Wiretap"
tagline: "See everything. From your tests to production."
layout: "product"
type: "product"
subdomain: wiretap
tier: pro
description: "**Wiretap Intercept** captures OpenTelemetry traces, logs, and events from every test with rich HTML reports. **Wiretap Console** gives you real-time traffic monitoring, chaos engineering, and MCP debugging in your running app."
docs_link: https://http4k.org/ecosystem/aether/reference/wiretap/
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/aether/reference/wiretap/
#    -   name: pricing
#        title: Pricing
#        url: "#pricing"
    -   name: http4k Pro
        title: http4k Pro
        url: https://http4k.org/pro
    -   name: http4k Enterprise Edition
        title: http4k Enterprise Edition
        url: https://http4k.org/enterprise
features:
    -   title: Intercept:<br>ZeroConfig
        icon: testability
        colour: green
        description: "**One annotation.** OpenTelemetry traces, span events, structured logs, and baggage **automatically captured and visualised** in rich HTML reports on test failure. No collector, no dashboard, no infrastructure. Just add the annotation and run your tests."
    -   title: Intercept:<br>InMemory
        icon: supportive
        colour: blue
        description: "**@RegisterExtension** for instrumented HTTP clients, traffic capture, **Chaos Engine**, and **trace analysis** - sequence, topology, timing, errors, and critical path. All in-process, no ports, full speed."
    -   title: Intercept:<br>Reports
        icon: footprint
        colour: indigo
        description: "**Self-contained HTML** with Gantt timelines, sequence diagrams, interaction topology, timing, error and critical path analysis, HTTP transaction detail, and captured stdout/stderr. **Export to markdown** for living documentation."
    -   title: Wiretap:<br>TrafficMonitor
        icon: support
        colour: pink
        description: "**Real-time HTTP traffic capture** with filtering, named views, and request replay. **See every request and response** flowing through your app. Inspect headers, bodies, and timing. Export transactions as HAR files."
    -   title: Wiretap:<br>OpenTelemetry
        icon: footprint
        colour: orange
        description: "Gantt chart trace visualisation with **sequence**, **interaction topology**, **timing**, **error isolation**, and **critical path** diagrams. **MCP-aware span naming** per OTel conventions. **Export as markdown**."
    -   title: Wiretap:<br>MCPPanel
        icon: support
        colour: cyan
        description: "A **pure Kotlin** MCP Inspector replacement built into your app. **Browse and invoke** tools, prompts, and resources. **Host and render MCP Apps** with interactive UI. Plus every Wiretap feature **exposed as MCP tools** for AI-assisted debugging."
    -   title: Wiretap:<br>ChaosEngine
        icon: supportive
        colour: violet
        description: "Inject **failures**, **latency**, and **error responses** into inbound and outbound traffic. Test resilience **without changing code**. Toggle chaos on and off at runtime from the UI or via MCP tools."
    -   title: Wiretap:<br>Dashboard & OpenAPI
        icon: testability
        colour: red
        description: "Home dashboard with **live stats**, **latency distribution**, traffic timeline charts, and JVM metrics. **Built-in HTTP client** for ad-hoc requests and embedded **Swagger UI** for your OpenAPI spec."
code_steps_title: "Four ways to Wiretap"
code_steps:
    -   title: "Intercept your tests"
        description: "Add **@ExtendWith(Intercept::class)** to any test class. Wiretap captures the OpenTelemetry data, and writes a Gantt-style HTML report on failure. That's it."
        file: "OtelCaptureTest.kt"
        code: "step1.kt"
        status: "&#10003; Tests passed: 1 of 1"
        status_kind: "pass"
    -   title: "Capture the traffic"
        description: "**@RegisterExtension** with your app factory gives full in-memory HTTP testing, with traffic capture and sequence diagrams across services."
        file: "TrafficCaptureTest.kt"
        code: "step2.kt"
        status: "&#10003; Tests passed: 1 of 1"
        status_kind: "pass"
    -   title: "Add the console"
        description: "Wrap your **HttpHandler** with **Wiretap()**. One function call adds the full console to your running app."
        file: "Main.kt"
        code: "step3.kt"
    -   title: "Ask Claude"
        description: "Connect **Claude Code** or any MCP client to **/_wiretap/mcp** for AI-assisted debugging and chaos testing."
        file: "Claude Code"
        image: "wiretap-claude.webp"
        alt: "Claude Code connected to the Wiretap MCP server"
showcase:
    -   title: Intercept JUnit Reports
        tabs:
            -   label: Traces
                image: wiretap-intercept-traces.webp
                alt: Intercept - Traces
            -   label: Traffic
                image: wiretap-intercept-traffic.webp
                alt: Intercept - Traffic
            -   label: Span Detail
                image: wiretap-intercept-span-detail.webp
                alt: Intercept - Span Detail
    -   title: Wiretap Developer Console
        tabs:
            -   label: Dashboard
                image: wiretap-console-dashboard.webp
                alt: Console - Dashboard
            -   label: OTel
                image: wiretap-console-otel.webp
                alt: Console - OTel
            -   label: OpenAPI
                image: wiretap-openapi.webp
                alt: Console - OpenAPI
            -   label: Chaos
                image: wiretap-chaos.webp
                alt: Console - Chaos
            -   label: MCP Inspector
                image: wiretap-console-mcp-inspector.webp
                alt: Console - MCP Inspector
            -   label: MCP Apps
                image: wiretap-console-mcp-apps.webp
                alt: Console - MCP Apps
pricing_table:
    id: prctbl_1TDPBkG47sNzv4yX1N2tTzB6
    key: pk_live_51QVe22G47sNzv4yXpAdUo8zZKsS97wLXlkTOBr6WILnYRIm3UYQ1WhMwz3azZMoTRnUzOwebV1m5E4FDicDtGUaG001uo16uL0
---
