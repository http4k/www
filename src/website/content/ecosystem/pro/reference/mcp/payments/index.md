---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Payments"
linkTitle: "Payments"
description: "Make clients pay to use your tools and capabilities, with x402 or MPP."
weight: 7
---

You can make a client pay to use an MCP server. http4k supports two payment protocols: x402 and MPP.

## x402

The `http4k-ai-mcp-x402` module adds the [x402 protocol](/ecosystem/pro/reference/x402/) to MCP. With it, you can require a cryptocurrency payment for each tool call. The payment information goes in the MCP `_meta` field of the tool request and response.

The module has two filters:

- `X402ToolFilter` is a `ToolFilter` that puts a payment requirement on one tool. The client sends the payment in `_meta["x402/payment"]`, and gets the settlement receipt back in `_meta["x402/payment-response"]`. When the payment is missing or not valid, the filter returns a structured `PaymentRequired` error.
- `McpFilters.X402PaymentRequired` is a lower-level `McpFilter`. It works on the raw MCP JSON-RPC requests, to require payment at the protocol level.

Both filters use a `PaymentCheck` function to decide whether a request is `Free` or `Required`. So one server can have free tools and paid tools:

{{< kotlin file="x402_tool_example.kt" >}}

## MPP

The `http4k-ai-mcp-mpp` module adds the [Machine Payments Protocol (MPP)](/ecosystem/pro/reference/mpp/) to MCP. With it, you can require payment for MCP calls. MPP has no facilitator, which x402 has: you implement `MppVerifier` yourself. The payment credentials go in the MCP `_meta` field of the request and response.

The module has two filters:

- `MppToolFilter` is a `ToolFilter` that puts a payment challenge on one tool. The client sends the credential in `_meta["org.paymentauth/credential"]`, and gets the receipt back in `_meta["org.paymentauth/receipt"]`. When the payment is missing or not valid, the filter returns a structured error with the challenges.
- `McpFilters.MppPaymentRequired` is a lower-level `McpFilter`. It works on the raw MCP JSON-RPC requests, so it can require payment for any capability: tools, prompts, resources and all the others.

Both filters use an `MppPaymentCheck` function to decide whether a request is `Free` or `Required`. So one server can have free capabilities and paid capabilities.

Use `MppToolFilter` to protect one tool:

{{< kotlin file="mpp_tool_example.kt" >}}

Use `McpFilters.MppPaymentRequired` to require payment for every MCP request, at the protocol level:

{{< kotlin file="mpp_mcp_filter_example.kt" >}}
