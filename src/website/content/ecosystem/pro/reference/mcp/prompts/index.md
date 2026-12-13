---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Prompts and completions"
linkTitle: "Prompts and completions"
description: "Make prompts from a client's inputs, and suggest values for their arguments."
weight: 3
---

A prompt lets the server make a prompt from the client's inputs. A prompt is a function, `typealias PromptHandler = (PromptRequest) -> PromptResponse`, that you can wrap in a `PromptFilter`. You bind it to a prompt definition, which uses the http4k Lens system to describe its arguments.

{{< kotlin file="prompt_example.kt" >}}

## Completions

A completion suggests values for an argument from the client's partial input, as autocomplete does. A completion is a function, `typealias CompletionHandler = (CompletionRequest) -> CompletionResponse`, that you can wrap in a `CompletionFilter`. You bind it to a prompt definition, which uses the http4k Lens system to describe its arguments.

{{< kotlin file="completion_example.kt" >}}
