---
type: ecosystem
category: Concept
ecosystem: http4k AI
title: Messages and Content
description: An overview of the LLM generated content model in http4k AI.
---

The http4k AI/LLM module uses **sealed class hierarchies** to provide type-safe, compile-time validated message structures with limited, well-defined options.

## Message Types

There are five main message types, each serving a specific purpose in the conversation flow:

{{< kotlin file="example.kt" region="message" >}}

## Multimodal Content Support

{{< kotlin file="example.kt" region="content" >}}

Messages can contain **multiple content types** - text, images, audio, video, PDFs, and custom formats. This enables rich, multimodal conversations with AI models.

## Resource Handling

Resources can be **referenced by URI** or **embedded as base64 binary data**, providing flexibility in how media is handled.

{{< kotlin file="example.kt" region="resource" >}}

## Tool Integration

Messages integrate seamlessly with [tool calling](../tools) - assistants can request tool executions, and tool results flow back as structured messages in the conversation.
