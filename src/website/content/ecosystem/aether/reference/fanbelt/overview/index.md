---
category: Reference
type: ecosystem
ecosystem: http4k Aether
title: "Fanbelt"
url: /ecosystem/aether/reference/fanbelt/
description: "Live, multi-user web apps on http4k: the server holds the state, and every open page updates as it changes."
---

Fanbelt is a library for live, multi-user web apps on http4k. The server holds all the state. Each change is an **operation**, which writes to storage and names what changed. Each part of a page is a **region**, which re-renders when something it read changes, and streams the new HTML to the browser over SSE, where [Datastar](https://data-star.dev) swaps it in. It's the [Orion technique](https://orion-tour.pages.dev/) on the JVM.

**Start here:** [the guide](/ecosystem/aether/reference/fanbelt/guide/) builds one app, a box office, one concept at a time. Then:

- [the reference](/ecosystem/aether/reference/fanbelt/reference/): the API of every concept;
- the how-to guides, for common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/);
- [the theory](/ecosystem/aether/reference/fanbelt/theory/): the model behind it, as rules to argue with;
- [the comparison](/ecosystem/aether/reference/fanbelt/comparison/): Fanbelt against the original Orion;
- [the glossary](/ecosystem/aether/reference/fanbelt/glossary/): every term, in one place.

**See it in a talk:** [the Fanbelt presentation](/fanbelt/presentation/) walks through the model and the box office, slide by slide.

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

Fanbelt is part of http4k Enterprise Edition. Its `-ee` releases come from [Enterprise Maven](/ecosystem/enterprise/reference/repository/).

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

## Storage

Every tenant shares one database, and each table has a `tenant` column. When an example uses a database, its `main` creates the tables at startup.

| Example | Runs on | Settings |
|---|---|---|
| Todos, box office | memory, one node | none |
| Features | memory, one node (`run`); two nodes in one process sharing memory (`runCluster`); Postgres with Redis (`runDistributed`) | none: `runDistributed` expects the Docker containers below |
| Chat (sl4k) | memory, one node; the deployed `main` adds Redis for the bus and presence | `REDIS_URL` for the deployed `main` only |

With Docker:

```
docker run -d --name fanbelt-pg -e POSTGRES_PASSWORD=secret -p 5432:5432 postgres:16
docker run -d --name fanbelt-redis -p 6379:6379 redis:7
./gradlew :http4k-fanbelt-examples-features:runDistributed
```

`runDistributed` runs as several nodes as it is: start it twice, and the two nodes share storage and the bus.

## Tests

`./gradlew test` runs the library's tests, and each example's scenarios through the domain, an emulated browser and headless Chromium, through Playwright. The Postgres and Redis tests start their own databases with Testcontainers, so they need Docker. Playwright downloads Chromium on first use. Its checks that someone has left wait a few seconds, because a closed tab is only noticed at the stream's next ping.
