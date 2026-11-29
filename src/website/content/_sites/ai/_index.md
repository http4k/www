---
sitemap:
    disable: true
title: "http4k AI"
tagline: "Imagine AI. But testable."
layout: "product"
type: "product"
subdomain: ai
tier: community
description: "Build LLM apps, MCP servers and AI agents on the JVM - and test every one of them **in-memory**. Every provider ships with a **Fake**, so your tests are **deterministic**, run **offline**, and never burn a single token."
docs_link: https://http4k.org/ecosystem/ai/
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/ai/
    -   name: mcp
        title: MCP
        url: https://mcp.http4k.org/
    -   name: a2a
        title: A2A
        url: https://a2a.http4k.org/
    -   name: wiretap
        title: Wiretap
        url: https://wiretap.http4k.org/
    -   name: http4k Pro
        title: http4k Pro
        url: https://http4k.org/pro
features:
    -   title: A Fake for<br>every provider
        icon: testability
        colour: green
        description: "**OpenAI**, **Anthropic**, **Azure**, **Ollama**, **LM Studio** and **TypeSafe** all ship with an **in-memory Fake**. No API keys, no network, no token bill. Run them in a unit test or start them as a real server."
    -   title: Deterministic<br>by design
        icon: supportive
        colour: blue
        description: "Script the exact response your test needs with a **ChatCompletionGenerator** or **DecisionAnswerer**. Same input, same output, every run. No more flaky assertions on model whims."
    -   title: Chaos<br>included
        icon: footprint
        colour: red
        description: "Every Fake is **chaos-enabled**. Inject latency, errors and outages to prove your app copes when the model is slow or down - before production finds out for you."
    -   title: One<br>interface
        icon: support
        colour: indigo
        description: "**Chat**, **StreamingChat**, **ImageGeneration** and **Decide** are single-function interfaces. Swap providers without touching application code, and **avoid vendor lock-in**."
    -   title: HTTP<br>transparency
        icon: testability
        colour: cyan
        description: "Every client is an http4k **HttpHandler**. Plug in any http4k client to add **metrics**, **tracing** and **debugging** - nothing is hidden behind a framework."
    -   title: Tiny<br>footprint
        icon: supportive
        colour: pink
        description: "**Minimal dependencies** and **zero reflection**. Perfect for **serverless** and security-conscious deployments. Use it from http4k, or from any JVM application."
    -   title: MCP<br>& A2A
        icon: footprint
        colour: violet
        description: "Build **MCP servers**, **MCP Apps** and **A2A agents** with [http4k Pro](https://http4k.org/pro). Test them **in-memory** with **testMcpClient()** - no ports, no flaky CI."
    -   title: See every<br>interaction
        icon: support
        colour: orange
        description: "Add [Wiretap](https://wiretap.http4k.org/) **Intercept** to your tests for **OpenTelemetry** capture, **HTML reports** and **sequence diagrams** of every LLM, MCP and agent call."
post_features_partial: product/code_steps.html
post_how_tos_partial: product/stack.html
code_steps_title: From prompt to passing test
code_steps_lede: "One tiny app, four steps. Every test below runs in milliseconds, offline, for free."
code_steps:
    -   title: Code against Chat
        description: "One function, one request, one result. Your app does not know which model is behind it, and it has a **fallback** for when the model fails."
        file: Sommelier.kt
        image: ai-step1.webp
        alt: A Sommelier app that codes against the Chat interface
    -   title: Test with a Fake
        description: "Plug in **FakeOpenAI**. The `Echo` generator makes every response **deterministic**. No network, no API key, no tokens."
        file: SommelierTest.kt
        image: ai-step2.webp
        alt: Testing the Sommelier against FakeOpenAI
        status: "&#10003; Tests passed: 1 of 1"
        status_kind: pass
    -   title: Break it on purpose
        description: "Switch on **chaos**. One line takes the model down, so you can **prove** that the fallback works - before production does it for you."
        file: SommelierChaosTest.kt
        image: ai-step3.webp
        alt: Testing the fallback with a chaotic FakeOpenAI
        status: "&#10003; Tests passed: 1 of 1"
        status_kind: pass
    -   title: Go live with any model
        description: "Swap in **Anthropic**, or any other provider. The same code, with **OpenTelemetry** tracing on every LLM call."
        file: Production.kt
        image: ai-step4.webp
        alt: Running the Sommelier against Anthropic in production
        status: "&#8644; Every LLM call traced with OpenTelemetry"
stack:
    title: The http4k AI stack
    lede: "From the HTTP wire to multi-agent systems, every layer is a plain function. Every layer is testable. Take only the layers you need."
    cta: "Ready to build? Start with the [http4k AI documentation](https://http4k.org/ecosystem/ai/), or experiment with MCP servers at the [http4k toolbox](https://toolbox.http4k.org)."
    here: You are here
    layers:
        -   name: Your AI app
            test:
                title: End-to-end, in-memory
                description: "Run the whole app in a test, then see every call as traces and sequence diagrams with **Wiretap**."
                module: { label: Wiretap, name: http4k-wiretap, group: org.http4k.pro }
            description: "Agents, copilots, MCP servers and AI-powered APIs - built from functions you can test."
            cap: true
            colour: white
        -   kicker: Protocols
            name: Agents that connect
            test:
                title: Protocol clients, in-memory
                description: "`testMcpClient()` and `testA2AJsonRpcClient()` talk to your server with no network at all."
                module: { label: MCP Testing, name: http4k-ai-mcp-testing, group: org.http4k.pro, test: true }
            description: "Serve tools, prompts and **MCP Apps** to Claude, Cursor and any MCP client. Build agents that talk to agents."
            tier: pro
            colour: violet
            groups:
                -   title: Model Context Protocol
                    group: org.http4k.pro
                    modules:
                        -   { label: SDK, name: http4k-ai-mcp-sdk }
                        -   { label: Client, name: http4k-ai-mcp-client }
                        -   { label: x402 payments, name: http4k-ai-mcp-x402 }
                        -   { label: MPP payments, name: http4k-ai-mcp-mpp }
                -   title: Agent2Agent
                    group: org.http4k.pro
                    modules:
                        -   { label: SDK, name: http4k-ai-a2a-sdk }
                        -   { label: Client, name: http4k-ai-a2a-client }
                        -   { label: MCP bridge, name: http4k-ai-mcp-a2a-bridge }
        -   kicker: LLM interface
            name: One interface, every model
            test:
                title: A function you can stub
                description: "**Chat** is a single function, so a test can replace it with a lambda. No framework, no mocking library."
            description: "Code against a single function. Swap the provider, keep your code - no vendor lock-in."
            tier: oss
            colour: blue
            interfaces: [Chat, StreamingChat, ImageGeneration, Decide]
            groups:
                -   title: Adapters
                    group: org.http4k
                    modules:
                        -   { label: OpenAI, name: http4k-ai-llm-openai }
                        -   { label: Anthropic, name: http4k-ai-llm-anthropic }
                        -   { label: Azure, name: http4k-ai-llm-azure }
                        -   { label: Gemini, name: http4k-ai-llm-gemini }
                        -   { label: TypeSafe, name: http4k-ai-llm-typesafe }
                        -   { label: LangChain4J, name: http4k-ai-langchain4j }
        -   kicker: Provider clients
            name: Real APIs, fake twins
            test:
                title: A Fake for every API
                description: "In-memory twins with **chaos** built in. Run one in a unit test, or start it as a server."
            description: "Low-level clients with **zero reflection**. Every one ships with an in-memory, chaos-enabled **Fake**."
            tier: oss
            colour: green
            groups:
                -   title: Clients and Fakes
                    group: org.http4k
                    modules:
                        -   { label: OpenAI, name: http4k-connect-ai-openai, fake: true }
                        -   { label: Anthropic, name: http4k-connect-ai-anthropic, fake: true }
                        -   { label: Azure, name: http4k-connect-ai-azure, fake: true }
                        -   { label: Ollama, name: http4k-connect-ai-ollama, fake: true }
                        -   { label: LM Studio, name: http4k-connect-ai-lmstudio, fake: true }
                        -   { label: TypeSafe, name: http4k-connect-ai-typesafe, fake: true }
        -   kicker: Foundation
            name: http4k Core
            test:
                title: HTTP as a function
                description: "Call any handler directly: `app(Request(GET, \"/\"))`. No server, no ports, no mocks."
            description: "Server as a Function. Every server, client, security filter and metric is built on **HttpHandler** - so every layer above composes, and every layer can be faked."
            tier: oss
            colour: orange
            interfaces: ["(Request) -> Response", HttpHandler, Filter]
            groups:
                -   group: org.http4k
                    modules:
                        -   { label: Core, name: http4k-core }
                        -   { label: Servers }
                        -   { label: HTTP clients }
                        -   { label: Security }
                        -   { label: Observability }
    tests:
        kicker: Cross-cutting
        title: Testable at every layer
---
