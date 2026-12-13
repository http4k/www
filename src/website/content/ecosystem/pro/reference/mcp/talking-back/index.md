---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Talking back to the client"
linkTitle: "Talking back to the client"
description: "Report progress, ask the client's LLM, and ask the user for more information."
weight: 5
---

On a streaming transport, each capability handler gets a `Client` object through its request. The server uses it to send messages back to the client while it handles the request. Some of these calls wait for the client to answer, and some do not. They work best when the client sends a progress token, which identifies the operation. Sampling and elicitation need one.

## Progress

`progress()` reports the progress of a long-running operation to the client.

{{< kotlin file="progress_example.kt" >}}

## Sampling

Sampling lets the server send a request, with context, to the client's LLM. The request must have a `ProgressToken`, which identifies the operation.

{{< kotlin file="sampling_example.kt" >}}

## Elicitation

Elicitation lets the server ask the user for more information to complete a task. The client shows the user a form, made from a schema that the server supplies. Use the `Client` from the request to send the elicitation request, then wait for the answer. The request must have a `ProgressToken`, which identifies the operation.

The user can accept, decline or cancel the request. The server handles each of these answers.

{{< kotlin file="elicitation_example.kt" >}}
