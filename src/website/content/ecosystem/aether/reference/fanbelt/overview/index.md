---
category: Reference
type: ecosystem
ecosystem: http4k Aether
title: "Fanbelt"
url: /ecosystem/aether/reference/fanbelt/
description: "Live, multi-user web apps on http4k: the server holds the state, and every open page updates as it changes."
---

Fanbelt is a framework for live, multi-user web apps on http4k. The server holds all the state. Each change is an **operation**, which writes to storage and names what changed. Each part of a page is a **region**, which re-renders when something it read changes, and streams the new HTML to the browser over SSE, where [Datastar](https://data-star.dev) swaps it in. It's the [Orion technique](https://orion-tour.pages.dev/) on the JVM.

**Start here:** [the tutorial](/tutorial/building_with_fanbelt/part1/) builds one app, a box office, one concept at a time. Then:

- [the reference](/ecosystem/aether/reference/fanbelt/reference/): the API of every concept, on pages for [data](/ecosystem/aether/reference/fanbelt/data/), [features](/ecosystem/aether/reference/fanbelt/features/), [jobs](/ecosystem/aether/reference/fanbelt/jobs/), [pages](/ecosystem/aether/reference/fanbelt/pages/), [tenancy](/ecosystem/aether/reference/fanbelt/tenancy/) and [running an app](/ecosystem/aether/reference/fanbelt/running/), with [storage](/ecosystem/aether/reference/fanbelt/storage/), [the backplane](/ecosystem/aether/reference/fanbelt/backplane/) and [testing](/ecosystem/aether/reference/fanbelt/testing/) on pages of their own;
- the how-to guides, for common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/);
- [the theory](/ecosystem/aether/reference/fanbelt/theory/): the model behind it, as rules to argue with;
- [the glossary](/ecosystem/aether/reference/fanbelt/glossary/): every term, in one place.

**See it in a talk:** [the Fanbelt presentation](/fanbelt/presentation/) walks through the model and the box office, slide by slide.

## The problem

Live, multi-user UIs usually get built twice. The browser has a state store, a cache, optimistic updates, an API client and a socket protocol to hear about other people's changes. The server has the database, an API shaped for the client, and push events. Each event carries enough data for the client to patch its copy. That's two copies of the state, kept in sync by hand.

Classic server rendering keeps one copy, in the database, and sends HTML. It's correct, but static: you see other people's changes when you refresh.

Fanbelt keeps the single copy and adds liveness: every screen updates when anything it shows changes, for everyone looking at it, with no second model in the browser.

## How it works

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

A region re-renders when something it read changes. Each read records the topics it touched, and the region subscribes to them. When one is published, the region re-reads once, renders for each viewer, and sends HTML only to the screens where it changed. There's no subscription list to maintain.

These two walk-throughs follow a box office: each theatre is a tenant, fans watch a show's seat map, and they reserve seats. `reserve` is the operation, `watching` is a presence, and `ShowSeat` is the id of one seat at one show.

### Bob opens a show

1. **Open.** Bob's browser asks for `/theatres/demo/shows/<show>`.
2. **Read.** In one transaction, the page checks Bob may view it, and each region reads its state. The seat map reads this show's bookings, and so records the topic `bookings:<show>`.
3. **Paint.** The page's template renders every region, and Bob sees the seats.
4. **Connect.** Datastar asks the same URL for an event stream: one connection for the whole page. Bob joins `watching`, and every header on the show counts him.
5. **Catch up.** The page carries a digest of each region it painted, so a region that changed since is sent now, and one that didn't sends nothing.
6. **Listen.** The seat map now listens for `bookings:<show>`. Nothing more is sent to Bob until it's published.

### Ann reserves F12

1. **Click.** Datastar posts to `shows/<show>/seats/F12/reserve`; the page's `<base>` makes that `/theatres/demo/shows/<show>/seats/F12/reserve`.
2. **Parse.** The lenses turn the path into a `ShowSeat`, and the cookie becomes `Actor.Fan(ann)`.
3. **Decide.** In one transaction, `reserve` finds F12 free, and Ann reserves it.
4. **Announce.** After commit, `bookings:<show>` is published.
5. **Answer.** Ann's POST gets a signals patch clearing any error. No HTML.
6. **Re-read.** Every region on this show that read its bookings re-reads, once, however many people are watching.
7. **Patch.** Each screen whose HTML changed, Ann's and Bob's alike, gets the new region down its stream, and Datastar morphs it into place.

## The principles

The server owns the truth. A change says *what* changed and never *how*. Liveness comes from what a view read. Everything you can see has an address. The [theory](/ecosystem/aether/reference/fanbelt/theory/) states them as rules to argue with.

## The rings

An app is built in rings, and each ring depends only on the rings inside it: the domain knows nothing of features, and a feature knows nothing of the web.

| Ring | What's in it |
|---|---|
| The domain | Plain Kotlin, no web: value types, rows and tables, and your logic over them |
| The feature | What people can see and do: states, rules, operations and presence. A test drives it with no HTTP |
| The web | http4k on the server, Datastar in the browser: routes, regions and pages |
| The app | Runtime and infrastructure in, a node out: storage, the bus, presence and jobs |

## Tenants

**Every request belongs to a tenant, and your code can't choose another.** A tenant is whatever your product calls its separate spaces, such as a theatre.

- **It's in the URL.** `/theatres/demo/…` belongs to `demo`. A tenant that doesn't exist is a 404, for every page, route and stream.
- **It has its own storage.** A feature is handed storage for one tenant, so the domain never names one.
- **Its writes don't interleave.** When two writes in one tenant overlap, the second sees what the first did.

## What Fanbelt does not do

- **No client state.** No store, no cache, no optimistic UI. Rich widgets can be islands, web components fed by attributes, but nothing on the client owns state: see [islands](/howto/build_live_ui_with_fanbelt/#islands).
- **No sync protocol.** No event payloads, no CRDTs. Topics name what to re-read.
- **No API to design.** Pages post what the user did and receive HTML.
- **No auth or policy.** Those are your app's, wired with ordinary http4k.

## Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    // the core: features, regions, pages, routes and in-memory storage for one node
    implementation("org.http4k:http4k-fanbelt")

    // storage: pick a library for document storage and your own tables
    implementation("org.http4k:http4k-fanbelt-exposed")
    implementation("org.http4k:http4k-fanbelt-jooq")

    // storage: pick a database
    implementation("org.http4k:http4k-fanbelt-postgres")
    implementation("org.http4k:http4k-fanbelt-mysql")

    // many nodes: a bus and shared presence over Redis
    implementation("org.http4k:http4k-fanbelt-redis")

    // the test kit
    testImplementation("org.http4k:http4k-fanbelt-testing")
}
```

{{< early_access >}}

## Modules

Like http4k, Fanbelt is a technology-free core, one module per technology, and a test kit. An app depends on the core and the adapters it uses.

| Module | What's in it | Brings in |
|---|---|---|
| `http4k-fanbelt` | Features, states, rules and operations; regions, pages and routes; tenancy; the bus; presence; jobs; in-memory storage, bus and presence for one node | http4k, values4k, tx4k |
| `http4k-fanbelt-exposed` | Document storage over Exposed, presence in a database table, and `tables.exposed { }` for your own tables | Exposed |
| `http4k-fanbelt-jooq` | Document storage over jOOQ, presence in a database table, and `tables.jooq { }` for your own tables | jOOQ |
| `http4k-fanbelt-postgres` | `PostgresDatabase` for storage, the tables' SQL (`PostgresSchema`), and a bus over `LISTEN/NOTIFY` | the Postgres driver |
| `http4k-fanbelt-mysql` | `MySqlDatabase` for storage, and the tables' SQL (`MySqlSchema`) | the MySQL driver |
| `http4k-fanbelt-redis` | A bus over Redis pub/sub, and presence in Redis | Lettuce |
| `http4k-fanbelt-testing` | The test kit: `TestTenant`, an emulated Datastar browser, a real-browser driver, several nodes in memory, and marble diagrams | |

Package names follow the concept, not the module: `ExposedPresenceBackend` is in `org.http4k.fanbelt.presence.exposed`.
