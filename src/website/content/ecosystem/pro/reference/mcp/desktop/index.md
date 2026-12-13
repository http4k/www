---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Desktop"
linkTitle: "Desktop"
description: "Connect Claude Desktop, Cursor and other StdIo clients to your MCP servers."
weight: 13
---

[http4k-mcp-desktop](https://github.com/http4k/mcp-desktop) connects a desktop client that uses StdIo, such as **Claude Desktop**, to your own MCP servers over HTTP or SSE, on your machine or remote. It is a small native application. Download it from the http4k GitHub, or build it from the source.

## Use it with Claude Desktop or Cursor

1. Download the `mcp-desktop` binary for your platform from [https://github.com/http4k/mcp-desktop](https://github.com/http4k/mcp-desktop), or install it with brew:

```bash
brew tap http4k/tap
brew install http4k-mcp-desktop
```

2. Configure [Claude Desktop](https://claude.ai/download) to use the `mcp-desktop` binary as an MCP server, with the configuration below. The configuration file is `claude_desktop_config.json`. You can also open it from the developer settings menu. You can add as many MCP servers as you like. In [Cursor](https://www.cursor.com/), use the `--transport http-nonstream` or `--transport jsonrpc` option.

```json
{
    "mcpServers": {
        "MyMcpServer": {
            "command": "http4k-mcp-desktop",
            // or path to the binary
            "args": [
                "--transport",
                "--http-stream",
                "--url",
                "http://localhost:3001/mcp"
            ]
        }
    }
}
```

## Build it from the source

1. Clone the [http4k MCP Desktop](https://github.com/http4k/mcp-desktop) repo.
2. Install a JDK that supports GraalVM.
3. Run `./gradlew :native-compile`. It builds the desktop client binary for your platform.
