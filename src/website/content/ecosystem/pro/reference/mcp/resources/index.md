---
category: Reference
type: ecosystem
tier: pro
ecosystem:
  - http4k Pro
  - http4k AI
  - http4k Enterprise
title: "MCP SDK: Resources"
linkTitle: "Resources"
description: "Let an MCP client read files, databases, websites and other data sources."
weight: 4
---

A resource lets a client read the contents of a data source, such as a file system, a database or a website. A resource is a function, `typealias ResourceHandler = (ResourceRequest) -> ResourceResponse`, that you can wrap in a `ResourceFilter`. A resource is static or templated. A template sets the limits of what the client can read.

{{< kotlin file="static_resource_example.kt" >}}

## Templated resources

A templated resource uses an RFC 6570 URI template. A client can read each resource whose URI matches the pattern:

{{< kotlin file="templated_resource_example.kt" >}}

## Directory resources

`DirectoryResources` exposes a directory of files as resources that a client can browse:

{{< kotlin file="directory_resources_example.kt" >}}
