---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Backplane"
linkTitle: "Backplane"
description: "How several Fanbelt nodes share changes and presence."
weight: 9
---

One node needs no backplane. To run several nodes, give every node the same [storage](/ecosystem/aether/reference/fanbelt/storage/), a **transport** and a shared **presence backend**, through `AppInfra(runtime, transport, presenceBackend) { runtime -> storage }`.

Here, every node of the box office from [Running an app](/ecosystem/aether/reference/fanbelt/running/) shares one Postgres database for its storage, transport and presence:

{{< kotlin file="nodes.kt" region="postgres" >}}

## How it works

- **Every node uses the same storage and the same transport,** so any node can serve any request. You need no sticky sessions.
- **The transport tells the other nodes which topics changed:** names only, no data.
- **If a message is lost, the heal catches it up:** every view re-reads (`FANBELT_BACKPLANE_HEAL`), and sends nothing if nothing changed.
- **Presence leases live in the shared presence backend,** so a dead node's viewers expire.

## Choices

- **Transport:** `PostgresTransport(dataSource)`, which keeps two of the data source's connections while it runs, or `RedisTransport(uri)`.
- **Presence:** `ExposedBackend(…).presence()` or `ExposedPresenceBackend(db)`, `JooqBackend(…).presence()` or `JooqPresenceBackend(dataSource)`, or `RedisPresenceBackend(uri)`. Presence in SQL needs the `fanbelt_presence` table from [Schema](/ecosystem/aether/reference/fanbelt/storage/#schema).
- **A backend is built from its connection details only.** A transport is handed the node's runtime when it starts. Presence is told the time on each call, so nodes in one process can share one presence backend.

**Gotcha:** MySQL has no transport, so several nodes on MySQL need `RedisTransport`. Here, the nodes keep their data in MySQL, and their transport and presence in Redis:

{{< kotlin file="nodes.kt" region="redis" >}}

## Jobs on several nodes

Each job runs on one node per key, under a lock that the storage takes. A node runs only the jobs it is given, so a worker process can run them over the same storage and transport, while the web nodes leave them out. See [Jobs](/ecosystem/aether/reference/fanbelt/jobs/).

## Settings

`FANBELT_PRESENCE_HEARTBEAT`, `FANBELT_PRESENCE_TTL` and `FANBELT_BACKPLANE_HEAL` tune the backplane. See [Settings](/ecosystem/aether/reference/fanbelt/running/#settings).

## Testing

`InMemoryCluster` runs several nodes in one test. See [Several nodes](/ecosystem/aether/reference/fanbelt/testing/#several-nodes).
