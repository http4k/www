---
title: "Live Apps with Fanbelt Part 1: Setting up"
description: What you'll build, how the tutorial is laid out, and setting up the box office
weight: 1
series: Live Apps with Fanbelt
---

This tutorial builds one app, a box office, from plain Kotlin values up to a live, multi-user page, one concept at a time. Each part adds one ring around the last: the domain, the feature, the web, and the app that runs it.

**Who it's for.** You know Kotlin and the web (HTTP, forms, cookies). You don't need to know http4k or Datastar, the small browser library Fanbelt uses: the web part introduces just enough of both.

**Before you start,** read [what Fanbelt is](/ecosystem/aether/reference/fanbelt/): the problem it solves, and how a page stays live. This tutorial shows how to build with it. The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the full API and its gotchas, and each step links to the part it uses.

## The box office

Fans reserve seats for a show. Everyone watching sees a seat go. When two fans click the same seat, one wins. A reservation lapses after five minutes, and checking out takes payment in the background.

## The steps

```
the domain       plain Kotlin, no web                            step
  values           every id and name is a type                     1
  rows, tables     typed access to the database                    2
  domain class     your logic over your rows                       3
the feature      what people can see and do, still no web
  feature, actor   one area of the app, and who acts in it         4
  states           stored, derived, and who is here              5–7
  rules            who may act, and what they get                  8
  operations       one block, in a transaction                     9
  TestTenant       drives it, with no HTTP                        10
the web          http4k on the server, Datastar in the browser    11
  routes           an operation bound to a POST                   12
  regions, pages   live parts of a page, over one stream       13–14
  viewers          who is watching, and what is theirs         15–16
  liveness         what happens on a click, end to end            17
the app          runtime and infrastructure in, a node out     18–21
```

Each theatre is a **tenant**: its own storage, in its own URL. Until step 12, where a route finds the tenant from the URL, everything runs inside one.

## Setting up

The box office runs in memory, so its build needs the core, a template engine, a server and the test kit:

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
    implementation("org.http4k:http4k-template-handlebars")
    implementation("org.http4k:http4k-server-jetty")
    testImplementation("org.http4k:http4k-fanbelt-testing")
}
```
