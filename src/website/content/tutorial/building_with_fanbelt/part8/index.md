---
title: "Live Apps with Fanbelt Part 8: Run it on many nodes"
description: Keep the data in Postgres, and run two nodes that stay in step
weight: 8
series: Live Apps with Fanbelt
---

So far the app keeps everything in memory, on one node. In this part it keeps its data in Postgres, and two nodes serve the same theatres. The app doesn't change: only `main` does.

## Step 1. Set up Postgres

Add the dependencies:

```kotlin
dependencies {
    implementation("org.http4k:http4k-fanbelt-exposed")
    implementation("org.http4k:http4k-fanbelt-postgres")
    implementation("com.zaxxer:HikariCP:7.1.0")
}
```

Start a database:

```shell
docker run --rm -p 5432:5432 -e POSTGRES_DB=boxoffice -e POSTGRES_HOST_AUTH_METHOD=trust postgres:17
```

## Step 2. The tables

Create `storage.kt`:

{{< kotlin file="storage.kt" >}}

- **The database stores each row as JSON,** so `BoxOfficeJson` registers every value type that the rows hold. If you miss one, nothing fails until runtime.
- **Fanbelt never creates tables.** `migrate` creates them: the list of tenants, one table for each `TableName`, the recorded jobs, and presence. Every statement is safe to run again.
- **The index serves the one filter the box office has:** `bookings(show)` reads the bookings where `show` is that show.

## Step 3. Two nodes

Change `main` in `App.kt`:

{{< kotlin file="App.kt" region="infra" >}}

{{< kotlin file="App.kt" region="main" >}}

- **`App` is the same as in Part 7.** It takes the infra, so the technology stays in `main`.
- **Each node has its own infra,** as it would in its own process. The infra holds three parts: the storage keeps the rows, the transport tells the other nodes which topics changed, and presence keeps who's watching. All three are in Postgres.
- **The two nodes share nothing but the database.** A browser can use either node.
- **Run `main` again, and the theatres are still there.** The migration changes nothing, and `open` answers `Rejected` for a theatre that already exists.

## Step 4. Run it

Run `main`. Open `http://localhost:9000/theatres/demo/` in one browser and `http://localhost:9001/theatres/demo/` in another, and go to the same show in both. Reserve a seat on one node, and it shows as taken on the other.

To keep the transport and presence in Redis, add `org.http4k:http4k-fanbelt-redis` and change only the infra: `AppInfra(runtime, RedisTransport(redis), RedisPresenceBackend(redis), ENV) { … }`. See [Backplane](/ecosystem/aether/reference/fanbelt/backplane/).

## Where to next

- **[The overview](/ecosystem/aether/reference/fanbelt/)** explains how Fanbelt works.
- **[The reference](/ecosystem/aether/reference/fanbelt/reference/)** has the API of every concept, including what this tutorial left out: background jobs and failure events.
- **[The how-to guides](/howto/)** have common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/).
