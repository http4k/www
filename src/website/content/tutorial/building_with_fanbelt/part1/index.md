---
title: "Building with Fanbelt Part 1: The idea"
description: The problem Fanbelt solves, the model behind it, and setting up the box office
weight: 1
series: Building with Fanbelt
---

This tutorial builds one app, a box office, from plain Kotlin values up to a live, multi-user page, one concept at a time. Each part adds one ring around the last: the domain, the feature, the web, and the app that runs it.

**Who it's for.** You know Kotlin and the web (HTTP, forms, cookies). You don't need to know http4k or Datastar, the small browser library Fanbelt uses: the web part introduces just enough of both.

**The example.** Fans reserve seats for a show. Everyone watching sees a seat go. When two fans click the same seat, one wins. A reservation lapses after five minutes, and checking out takes payment in the background. Every snippet is from [examples/boxoffice](https://github.com/http4k/fanbelt-examples/tree/master/boxoffice). The API of every concept is in the [reference](/ecosystem/aether/reference/fanbelt/reference/), and common patterns are in the [how-to guides](/howto/).

**See it first.** Run `./gradlew :http4k-fanbelt-examples-boxoffice:run`, open `http://localhost:9000/` and pick a show. Open the same address in a second browser, or in a private window so it's a second fan, and pick the same show. Reserve a seat in one and watch it go in the other.

---

## The problem

Live, multi-user UIs usually get built twice. The browser has a state store, a cache, optimistic updates, an API client and a socket protocol to hear about other people's changes. The server has the database, an API shaped for the client, and push events. Each event carries enough data for the client to patch its copy. That's two copies of the state, kept in sync by hand.

Classic server rendering keeps one copy, in the database, and sends HTML. It's correct, but static: you see other people's changes when you refresh.

Fanbelt keeps the single copy and adds liveness: every screen updates when anything it shows changes, for everyone looking at it, with no second model in the browser.

## The idea

**A page is drawn once, then kept live.** The first paint is a GET:

```
browser ───────────▶ page ──────────────▶ regions ───────────▶ browser
opens the            checks who is        each reads its       shows the whole
show's URL           viewing              state, in one        page, as plain
                                          transaction          HTML
```

That's plain server rendering: one copy of the state, read and rendered as HTML. Then the browser asks the same URL for a stream, which adds the liveness:

```
browser ───────────▶ stream ────────────▶ regions ───────────▶ quiet
Datastar asks the    one connection;      listen for the       nothing is sent
same URL for a       sends what           topics their         until one is
stream               changed since        reads touched        published
                     the paint
```

**Then every change is this loop:**

```
browser ───────────▶ route ─────────────▶ operation ─────────▶ bus
a click posts        a POST, bound        changes the          after commit, a
                     to one operation     database, says       topic: the name
                                          which states         of what changed
                                          changed
                                                                   │
                                                                   ▼
browser ◀─────────── stream ◀──────────── region ◀──────────── subscribed
the new HTML         the page's one       a live part of a     every region
is swapped in        open connection      page: re-reads,      showing that
                                          re-renders           state
```

A POST never answers with new UI. It runs an **operation**, which writes to storage and says *which states it changed*. Every open page showing one of those states is subscribed to it. Each re-reads the state, re-renders that part of itself (a **region**), and sends the HTML down the page's one stream. You still write the domain, the views and the templates. The loop asks two things of that code: an operation names what changed, and a region reads through states, so its reads record what to listen for.

### The principles

The server owns the truth. A change says *what* changed and never *how*. Liveness comes from what a view read. Everything you can see has an address. The [theory](/ecosystem/aether/reference/fanbelt/theory/) states them as rules to argue with.

### The rings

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

Each ring depends only on the rings inside it: the domain knows nothing of features, and a feature knows nothing of the web.

## Tenants

**Every request belongs to a tenant, and your code can't choose another.** A tenant is whatever your product calls its separate spaces; here, a theatre.

- **It's in the URL.** `/theatres/demo/…` belongs to `demo`. A theatre that doesn't exist is a 404, for every page, route and stream.
- **It has its own storage.** A feature is handed storage for one tenant, so the domain never names one.
- **Its writes don't interleave.** When two writes in one tenant overlap, the second sees what the first did.

Until step 12, where a route finds the tenant, everything runs inside one.

## Setting up

Fanbelt is split into modules the way http4k is: a technology-free `core`, one module per technology, and a test kit. The [README](/ecosystem/aether/reference/fanbelt/) lists them all. The box office runs in memory, so its build is:

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
    implementation("org.http4k:http4k-template-handlebars")
    implementation("org.http4k:http4k-server-jetty")
    implementation("org.http4k:http4k-compression")
    testImplementation("org.http4k:http4k-fanbelt-testing")
}
```
