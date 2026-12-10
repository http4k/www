---
layout: howto
title: "Run Fanbelt in production"
description: Recipes for SQL storage, stored-row changes and production settings in Fanbelt apps
tags: [ "Fanbelt" ]
---

### Gradle setup

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
    implementation("org.http4k:http4k-fanbelt-postgres")
    implementation("org.http4k:http4k-fanbelt-exposed")
    implementation("org.http4k:http4k-fanbelt-jooq")
}
```

[Fanbelt](/ecosystem/aether/reference/fanbelt/) is part of http4k Enterprise Edition. Its `-ee` releases come from [Enterprise Maven](/ecosystem/enterprise/reference/repository/). The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the API.

### Your own SQL tables

For joins, aggregates or a table another system owns, use your own tables inside the operation's transaction. `tables.sql { }` gives the tenant and the JDBC connection, on SQL storage only. The [todo example](https://github.com/http4k/fanbelt-examples/tree/master/todo)'s `SqlTodos` keeps its todos this way, in raw JDBC.

{{< kotlin file="sql.kt" region="table" >}}

{{< kotlin file="sql.kt" region="usage" >}}

- **Exposed** covers `TenantTable`s in reads, joins (outer ones included), subqueries, inserts, updates and deletes, but not raw SQL. It can't filter an aliased `TenantTable`, so `query { }` refuses one in its FROM or joins (self-joins included); an alias inside a subquery isn't caught. **jOOQ** covers aliases and self-joins too, and refuses an insert from a select.
- **Make tenant columns `NOT NULL`.** To keep an outer join's unmatched rows, jOOQ lets a NULL tenant through.
- **Make tenant columns refer to `fanbelt_tenants`:** `tenant VARCHAR(100) NOT NULL REFERENCES fanbelt_tenants (tenant) ON DELETE CASCADE`. Then a write in a tenant that doesn't exist is `Hidden`, and a deleted tenant's rows go with it.
- **Row-level security** on Postgres covers everything, raw SQL included:

  ```sql
  ALTER TABLE room_stats ENABLE ROW LEVEL SECURITY;
  CREATE POLICY tenant_rows ON room_stats USING (tenant = current_setting('fanbelt.tenant', true));
  ```

- **Gotcha:** the app's database user must not own the table or have `BYPASSRLS`, or the policy is skipped.
- **Gotcha:** MySQL has no row-level security, so on MySQL raw SQL must filter by tenant itself.
- **Gotcha:** on Postgres storage, Exposed code inside an operation or a read runs on that transaction. A `transaction(db) { }` on the storage's `Database` joins it and opens no connection: in a read it is read-only, and in an operation it commits or rolls back with the operation.

### Evolving stored rows

Rows are JSON, so the data class is the schema. Adding a field with a default needs no migration, unless you filter or sort on it: rows stored before it don't have it, so on Postgres they compare as missing, not as the default. Backfill it first. Anything else, renaming a field included, is a data migration (filters name fields by Kotlin property, so `@Json(name = …)` can't keep the old name for them). Old and new nodes run side by side during a deploy, so roll it out in three steps:

1. **Expand:** deploy code that reads both shapes and writes the new one.
2. **Migrate:** rewrite the old rows: `UPDATE notes SET doc = jsonb_set(doc - 'text', '{body}', doc -> 'text') WHERE doc ? 'text'` on Postgres.
3. **Contract:** deploy code that reads only the new shape.

A row that fails to decode shows its region's fallback, so add a test that reads a row in the old shape. The same care applies to signals classes, region ids and job keys.

### Production

- **JSON:** database storage writes rows as JSON, so register every value type the rows use in one JSON object (`object TodoJson : ConfigurableMoshi(standardConfig().withFanbeltMappings().value(TodoId).value(TodoTitle).done())`), and pass it to `storage(json)`. A missing one only fails at runtime.
- **Schema:** your migrations create one document table per `TableName`, `fanbelt_tenants`, `fanbelt_jobs` if you run jobs, and `fanbelt_presence` if presence is in SQL. The [reference](/ecosystem/aether/reference/fanbelt/reference/#schema) shows the SQL for each, and `PostgresSchema` or `MySqlSchema` gives it to Kotlin migrations (`documents(name)`, `tenants()`, `jobs()`, `presence()`). Every statement runs again safely. On MySQL, also run `MySqlSchema.locks()`: its table queues each tenant's writes. On Postgres, add an expression index for every field you filter on: `CREATE INDEX ON journal ((doc -> 'ticket'))` (`eq`, `neq` and `oneOf` compare `doc -> 'field'`; a nested field is `doc -> 'address' -> 'city'`). A text field you sort or range on needs `CREATE INDEX ON people (((doc ->> 'name') COLLATE "C"))`. Without one, every redraw scans the table. On MySQL, a filter reads all of the tenant's rows. Put a query that needs an index in `tables.sql { }`, on a table of your own. Don't index a path inside `doc` on MySQL: MySQL then gives wrong answers to filters on that field. Fanbelt never creates schema.
- **Several nodes:** point every node at the same storage and the same transport. No sticky sessions.
- **Postgres behind a pooler:** `PostgresTransport` needs a direct or session-mode connection. A transaction-mode pooler (the default URL on Neon, Supabase, Heroku and others) silently delivers nothing.
- **Proxies:** every stream is pinged every `FANBELT_STREAM_KEEPALIVE` (default 2 s), which keeps it open through a proxy and notices a closed tab within about two intervals. Keep idle timeouts above 15 seconds, don't buffer `text/event-stream`, and serve browsers HTTP/2.
- **Redraws:** keep `FANBELT_REDRAW_LIMIT` (default 8) below your connection pool's size. It caps how many live re-reads a node runs at once, and `RedrawWaited` and `AccessWaited` events show a node at its limit. All the settings are in the [reference](/ecosystem/aether/reference/fanbelt/reference/#settings).
- **Presence leases:** a node renews its leases on a heartbeat. If it can't reach the presence backend for longer than the lease, its members drop out for everyone, and come back once it can, republished to every node.
- **Presence reads:** a read fetches each presence topic the first time it asks for it, inside its read transaction. Keep the presence backend close to the nodes: Redis presence waits up to a second for a reply. A read that loops over many keys of one presence state makes a call for each key.
- **A busy tenant:** on Postgres, a tenant's writes queue behind one lock (`TenantLocking`, the default). When one tenant has many independent things being written at once, such as rooms in a busy space, give the backend `PostgresDatabase(KeyLocking)`. Each operation then locks its rule's key instead, so writes to different keys run side by side; one with no key still locks the whole tenant. The costs:
  - writes run `SERIALIZABLE`, so clashing writes are retried, and fail with a 500 if the retries run out; to allow more, give the database a `retryPolicy`, as in `PostgresDatabase(KeyLocking, retryPolicy)`;
  - writes to the same key wait for each other, and each runs once when its operation claims the key before anything else;
  - each keyed write makes a few more round trips than a tenant-locked one;
  - without an index on every filtered field, one tenant's scan can make another tenant's writes retry;
  - a cursor saved as "everything up to here" can miss a row that commits late.
- **Your own locking:** implement `WriteLocking` and pass it as `PostgresDatabase(locking)`. Anything that locks less than the whole tenant needs `Isolation.Serializable`, or concurrent writes silently lose updates. To make writes queued on one lock run once, as `KeyLocking` does, set `beginsAtClaim` and implement `lockThenBegin`, so a write waits for its lock before its transaction begins.
- **Past a few nodes:** use Redis for transport and presence, route requests by tenant at the load balancer, and keep every read on the primary: Fanbelt has no replica reads, because a redraw would read a replica before it has the change it was told about.
- **Health:** wrap the app in `ReportFailures(events)`, with no inner `CatchAll`. Failures and recoveries arrive on `events` (`BackplaneDisconnected` then `BackplaneReconnected`, `PresenceRenewalFailed` then `PresenceRecovered`, and so on). SQL storage reports a connection it drops from its pool as `StorageConnectionDiscarded`, a lock it couldn't release as `LockReleaseFailed`, and a lock session it opened again as `LockSessionReopened`, for an http4k `ReadinessCheck`. Every event raised inside a tenant carries it, read with `eventTenant(event)`.
- **Deploys:** pages reconnect by themselves. Changing a stored row beyond adding a defaulted field you don't filter or sort on is a migration: see [evolving stored rows](#evolving-stored-rows).
