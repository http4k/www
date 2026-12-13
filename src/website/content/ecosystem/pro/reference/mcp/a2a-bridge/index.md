---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: A2A bridge"
linkTitle: "A2A bridge"
description: "Expose an A2A agent to any MCP client as an MCP server."
weight: 11
---

The `http4k-ai-mcp-a2a-bridge` module wraps an [A2A](/ecosystem/pro/reference/a2a/) agent as a full MCP HTTP server. An LLM in any MCP client, such as Claude Desktop or Cursor, can then find the agent and talk to it. You write no integration code.

When you make the bridge, it gets the agent card once. It puts the name, description and skills of the agent into the description of the `send_message` tool, so the LLM knows what the agent can do before it calls it. The bridge has four tools:

- `send_message` sends a text message to the agent. Add a `contextId` for a conversation of more than one turn.
- `get_task` gets the current state of a task: its status, artifacts and history.
- `cancel_task` cancels a running task.
- `list_tasks` lists tasks, filtered by context or status.

Each response is MCP `structuredContent`. The LLM gets the full A2A `Task` or `Message`, with its `taskId`, `contextId` and `artifacts`, so it can make the next call.

The bridge sends the `Authorization` header of each MCP request on to the A2A agent. So each MCP caller authenticates as itself.

{{< kotlin file="a2a_bridge_example.kt" >}}
