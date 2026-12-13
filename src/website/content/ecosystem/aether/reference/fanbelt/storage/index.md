---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Storage"
linkTitle: "Storage"
description: "Where a Fanbelt app keeps its data, and the SQL that creates it."
weight: 7
---

Storage keeps each tenant's rows, its recorded jobs and the list of tenants. `AppInfra` builds it from the runtime, with its last argument: `AppInfra(runtime) { runtime -> storage }`. If you give it no storage, it keeps everything in memory, on one node.

## Choices

- **In memory:** `InMemoryDocumentStorage()`, on one node.
- **Exposed:** `ExposedBackend(dataSource, PostgresDatabase(), runtime.events).storage(json)`, or `ExposedDocumentStorage(db, json, PostgresDatabase(), runtime.events)`.
- **jOOQ:** `JooqBackend(dataSource, PostgresDatabase(), runtime.events).storage(json)`, or `JooqDocumentStorage(dataSource, json, PostgresDatabase(), runtime.events)`.
- **The database:** `PostgresDatabase()`, `PostgresDatabase(KeyLocking)`, or `MySqlDatabase()` on MySQL.
- **Write locking:** on Postgres, each tenant's writes wait for one lock by default. `PostgresDatabase(KeyLocking)` locks each operation's rule key instead, so writes to different keys run side by side, but clashing writes are retried and a saved cursor can miss rows. See [Recipe: production](/howto/run_fanbelt_in_production/#production).

Pick the backend for the library your own tables use (`tables.exposed { }` or `tables.jooq { }`). Both keep the same tables, so a change of backend is a change of wiring. Each storage brings the locks that [jobs](/ecosystem/aether/reference/fanbelt/jobs/) take. SQL storage reports what it recovers from to the events it is built with.

Here, the box office from [Running an app](/ecosystem/aether/reference/fanbelt/running/) keeps its rows in Postgres through Exposed:

{{< kotlin file="storage.kt" region="exposed" >}}

Or through jOOQ:

{{< kotlin file="storage.kt" region="jooq" >}}

**Gotcha:** for storage and presence in one SQL database, build both over one Exposed `Database` (one `ExposedBackend` does this), or over one `DataSource` on jOOQ. Otherwise each read that shows presence holds two connections.

## Schema

Fanbelt never creates schema. Your migrations run this SQL, and every statement is safe to run again. For migrations written in Kotlin, `PostgresSchema` and `MySqlSchema` give the same statements: `tenants()`, `documents(name)`, `jobs()`, `presence()`, and on MySQL `locks()`. Create `fanbelt_tenants` first: every document table and `fanbelt_jobs` refer to it, so a tenant's rows are deleted with it.

Here, a migration creates the tenants, the box office's `orders` and the recorded jobs:

{{< kotlin file="storage.kt" region="migration" >}}

**Postgres:**

```sql
-- fanbelt_tenants, the tenants
CREATE TABLE IF NOT EXISTS fanbelt_tenants (tenant VARCHAR(100) NOT NULL UNIQUE, id TEXT NOT NULL, seq BIGSERIAL NOT NULL, doc JSONB NOT NULL, PRIMARY KEY (tenant, id));
CREATE INDEX IF NOT EXISTS fanbelt_tenants_tenant_seq ON fanbelt_tenants (tenant, seq);

-- A document table, one for each TableName: here `orders`
CREATE TABLE IF NOT EXISTS orders (tenant VARCHAR(100) NOT NULL REFERENCES fanbelt_tenants (tenant) ON DELETE CASCADE, id TEXT NOT NULL, seq BIGSERIAL NOT NULL, doc JSONB NOT NULL, PRIMARY KEY (tenant, id));
CREATE INDEX IF NOT EXISTS orders_tenant_seq ON orders (tenant, seq);

-- fanbelt_jobs, if the app runs jobs
CREATE TABLE IF NOT EXISTS fanbelt_jobs (tenant VARCHAR(100) NOT NULL REFERENCES fanbelt_tenants (tenant) ON DELETE CASCADE, id TEXT NOT NULL, seq BIGSERIAL NOT NULL, doc JSONB NOT NULL, PRIMARY KEY (tenant, id));
CREATE INDEX IF NOT EXISTS fanbelt_jobs_tenant_seq ON fanbelt_jobs (tenant, seq);

-- fanbelt_presence, if presence is kept in Postgres
CREATE TABLE IF NOT EXISTS fanbelt_presence (key TEXT NOT NULL, connection VARCHAR(64) NOT NULL, who TEXT NOT NULL, expires_at BIGINT NOT NULL, value TEXT NULL, PRIMARY KEY (key, connection));
```

**MySQL:**

```sql
-- fanbelt_tenants, the tenants
CREATE TABLE IF NOT EXISTS fanbelt_tenants (tenant VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id_hash BINARY(32) AS (UNHEX(SHA2(id, 256))) STORED NOT NULL, seq BIGINT NOT NULL AUTO_INCREMENT, doc JSON NOT NULL, PRIMARY KEY (tenant, id_hash), UNIQUE KEY fanbelt_tenants_seq (seq), KEY fanbelt_tenants_tenant_seq (tenant, seq), KEY fanbelt_tenants_tenant_id (tenant, id(255)), UNIQUE KEY fanbelt_tenants_tenant (tenant));

-- A document table, one for each TableName: here `orders`
CREATE TABLE IF NOT EXISTS orders (tenant VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id_hash BINARY(32) AS (UNHEX(SHA2(id, 256))) STORED NOT NULL, seq BIGINT NOT NULL AUTO_INCREMENT, doc JSON NOT NULL, PRIMARY KEY (tenant, id_hash), UNIQUE KEY orders_seq (seq), KEY orders_tenant_seq (tenant, seq), KEY orders_tenant_id (tenant, id(255)), CONSTRAINT orders_tenant FOREIGN KEY (tenant) REFERENCES fanbelt_tenants (tenant) ON DELETE CASCADE);

-- fanbelt_jobs, if the app runs jobs
CREATE TABLE IF NOT EXISTS fanbelt_jobs (tenant VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, id_hash BINARY(32) AS (UNHEX(SHA2(id, 256))) STORED NOT NULL, seq BIGINT NOT NULL AUTO_INCREMENT, doc JSON NOT NULL, PRIMARY KEY (tenant, id_hash), UNIQUE KEY fanbelt_jobs_seq (seq), KEY fanbelt_jobs_tenant_seq (tenant, seq), KEY fanbelt_jobs_tenant_id (tenant, id(255)), CONSTRAINT fanbelt_jobs_tenant FOREIGN KEY (tenant) REFERENCES fanbelt_tenants (tenant) ON DELETE CASCADE);

-- fanbelt_presence, if presence is kept in MySQL
CREATE TABLE IF NOT EXISTS fanbelt_presence (`key` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, key_hash BINARY(32) AS (UNHEX(SHA2(`key`, 256))) STORED NOT NULL, connection VARCHAR(64) NOT NULL, who TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, expires_at BIGINT NOT NULL, value TEXT NULL, PRIMARY KEY (key_hash, connection), KEY fanbelt_presence_key (`key`(255)));

-- fanbelt_locks, which queues each tenant's writes
CREATE TABLE IF NOT EXISTS fanbelt_locks (tenant VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL PRIMARY KEY);
```

### Table structure

Every document table has the same four columns, whatever its rows hold. `fanbelt_tenants` and `fanbelt_jobs` have them too, and Fanbelt writes those itself.

| Column | What it holds |
|---|---|
| `tenant` | The tenant's id. |
| `id` | The row's id as text: the value its value type wraps. |
| `seq` | A number the database gives each row as it's inserted. An update keeps it. `Oldest` and `Newest` sort by it, and a `Cursor` is one. |
| `doc` | The whole row as JSON, written with the JSON object you give the storage. |

On MySQL, `id_hash`, a hash of `id`, is the primary key in place of `id`.

Here, the box office's `orders` table holds one `Order(id, fan, seats = 2, status = Pending)` for the tenant `acme`:

| tenant | id | seq | doc |
|---|---|---|---|
| `acme` | `0f8b9d64-…` | `1` | `{"id":"0f8b9d64-…","fan":"3c2e1a90-…","seats":2,"status":"Pending"}` |

A filter reads a field inside `doc`, so add an index for each field you filter on. On Postgres, for the orders of one fan:

```sql
CREATE INDEX IF NOT EXISTS orders_fan ON orders ((doc -> 'fan'));
```

A text field you sort or range on needs `COLLATE "C"`: `CREATE INDEX ON people (((doc ->> 'name') COLLATE "C"))`. On MySQL, don't index a path inside `doc`. See [Recipe: production](/howto/run_fanbelt_in_production/#production).

## Limitations

- `page()` sorts by one field, and has no joins or aggregates beyond `count`. Beyond that, filter a bounded set in Kotlin, or use [your own SQL tables](/howto/run_fanbelt_in_production/#your-own-sql-tables).
- Document storage suits new data. An app over an existing relational schema keeps most of its data in [its own SQL tables](/howto/run_fanbelt_in_production/#your-own-sql-tables), beside the documents.
