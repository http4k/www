---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Message formats"
linkTitle: "Message formats"
description: "Print HTTP messages in wire format, or as a curl command you can replay."
weight: 8
---

## Wire format

The `toString()` of an http4k `HttpMessage` gives the message in HTTP wire format. This makes it simple to capture streams of HTTP messages and replay them later.

## curl

`toCurl()` makes a `curl` command for a request. Put it in audit logs, so that you can replay the exact request when you need to:

{{< kotlin file="curl_format.kt" >}}
