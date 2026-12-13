---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK"
url: /ecosystem/pro/reference/mcp/
description: Feature overview of the http4k-ai-mcp-sdk module
aliases:
    - /ecosystem/http4k/reference/mcp/
    - /ecosystem/ai/reference/mcp/
---

The [Model Context Protocol](https://modelcontextprotocol.info/) (MCP) is an open standard, made by Anthropic, for how apps give information to AI language models. It is one way to connect a model to data sources and tools. An MCP service runs on a server or serverless.

http4k has two parts for MCP. The `http4k-ai-mcp-sdk` module builds MCP servers in Kotlin, with the simple, composable functions of http4k. Each capability is a **binding** between a description of the capability and a function that implements it. The [http4k-mcp-desktop](/ecosystem/pro/reference/mcp/desktop/) application connects your server to a desktop client such as **Claude Desktop**.

**Try it out:** the [http4k Toolbox](https://toolbox.http4k.org) has a full MCP app to download and install. It connects to Claude Desktop and other MCP clients.

**The reference:**

- the capabilities a server gives: [tools](/ecosystem/pro/reference/mcp/tools/), [prompts and completions](/ecosystem/pro/reference/mcp/prompts/) and [resources](/ecosystem/pro/reference/mcp/resources/);
- [talking back to the client](/ecosystem/pro/reference/mcp/talking-back/): progress, sampling and elicitation;
- [capability packs](/ecosystem/pro/reference/mcp/capability-packs/), [payments](/ecosystem/pro/reference/mcp/payments/) and [MCP Apps](/ecosystem/pro/reference/mcp/apps/);
- running and connecting: [servers](/ecosystem/pro/reference/mcp/servers/), [the client](/ecosystem/pro/reference/mcp/client/), [the A2A bridge](/ecosystem/pro/reference/mcp/a2a-bridge/) and [the desktop app](/ecosystem/pro/reference/mcp/desktop/);
- [testing](/ecosystem/pro/reference/mcp/testing/) and [observability](/ecosystem/pro/reference/mcp/observability/).

## Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}

    // for general MCP server development
    implementation("org.http4k.pro:http4k-ai-mcp-sdk")

    // if you want to connect to an MCP server
    implementation("org.http4k.pro:http4k-ai-mcp-client")

    // if you want to test MCP servers or MCP Apps
    implementation("org.http4k.pro:http4k-ai-mcp-testing")

    // for x402 payment-protected MCP tools
    implementation("org.http4k.pro:http4k-ai-mcp-x402")

    // for MPP payment-protected MCP tools
    implementation("org.http4k.pro:http4k-ai-mcp-mpp")

    // for exposing an A2A agent as MCP tools (the A2A bridge)
    implementation("org.http4k.pro:http4k-ai-mcp-a2a-bridge")
}
```

## How MCP works

MCP uses JSON-RPC between the client and the server. The client sends messages to the server, and the server sends messages back to the client asynchronously. MCP defines a set of standard capabilities that a server or a client can give. With them, a pre-trained model can use live data and APIs to answer a user. They also give several MCP entities a standard way to talk to each other, for agentic behaviour.

### Transports

MCP supports these transports:

- **HTTP Streaming:** the client connects over SSE (it accepts `application/event-stream`) or plain HTTP (it accepts `application/json`). To resume and replay an SSE stream, the client calls GET with the `Last-Event-ID` header. All traffic goes through the `/mcp` endpoint.
- **Server Sent Events + HTTP:** the client opens an SSE connection on `/sse`, and the server can send messages on it at any time. The client sends its requests and notifications over HTTP to the `/messages` endpoint, and the responses come back over SSE.
- **Standard IO:** the client starts a process, and they send JSON-RPC messages over standard input and output.

The SDK makes servers for HTTP Streaming, SSE, StdIo and WebSockets. For a StdIo server, we recommend that you compile it with GraalVM, so it is easy to distribute.

### Capabilities

The server or the client gives each capability. You install each capability in the server separately, and the client uses the server through them:

- **Tools:** the server exposes a tool, and the client calls it to do a task. A tool has a description, and a JSON Schema for its inputs and outputs.
- **Prompts:** the server makes a prompt from the inputs of a client, so the prompt fits the data of the client.
- **Resources:** the server exposes text or binary content, and the client reads it. An example is a browser tool that reads web pages.
- **Roots:** the client gives the server a list of file roots, to resolve file paths.
- **Completions:** the server suggests values for the arguments of a prompt or a resource.
- **Sampling:** the server asks the LLM of a connected client to complete text or binary content.
- **Elicitation:** the server asks the user for more information, with a form made from a schema that it supplies.
- **Tasks:** the server makes and manages long-running asynchronous operations, and tracks their progress.

### Supported protocol versions

| Protocol | Version            | Description |
|----------|--------------------|-------------|
| **MCP** | 2025-11-25 + Draft | Core protocol with Tasks, Elicitation, and Sampling support |
| **MCP Apps** | 2026-01-26         | Server-rendered UI components for Claude Desktop and other MCP clients |
