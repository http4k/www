---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: MCP Apps"
linkTitle: "MCP Apps"
description: "Show a UI that your server renders, inside the MCP client."
weight: 8
---

An MCP app combines a tool and a resource to show a UI that the server renders. When the LLM calls the tool, the client shows the HTML from the resource. Use an app for an interactive dashboard, a form or a visualisation.

{{< kotlin file="mcp_app_example.kt" >}}

The metadata of an app sets its security and permissions:

- The Content Security Policy (CSP) sets the domains that the app can connect to, and load resources and frames from.
- Permissions ask for access to the camera, the microphone, the location or the clipboard.
- Visibility sets who can see the app: the model, the app UI, or both.

## Apps host

`McpAppsHost` is a local HTTP server that runs many MCP apps, for example to test them. It has endpoints to list the apps, read their resources and call their tools.

{{< kotlin file="mcp_apps_host_example.kt" >}}
