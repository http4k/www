---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Data"
linkTitle: "Data"
description: "Value types, rows, tables and the domain class over them."
weight: 2
---

This page covers your data: value types, the rows that hold them, the tables that store the rows, and the domain class over the tables. The examples come from the box office, where fans reserve seats at shows.

## Values and rows

Every id and domain string is a value type:

{{< kotlin file="boxoffice.kt" region="values" >}}

A row is a data class with an `id`:

{{< kotlin file="boxoffice.kt" region="rows" >}}

Two ids name the same row when their values are equal. `update` can't change a row's id. To change it, delete the row and insert a new one. An id made of parts is a value type built from them, as `ShowSeat` is built from a show and a seat. Store any part you filter on as a field of its own, as `Booking` stores `show`.

Register every value type that a row stores in one JSON object, and pass that object to [database storage](/ecosystem/aether/reference/fanbelt/storage/). If you miss one, nothing fails until runtime:

{{< kotlin file="boxoffice.kt" region="json" >}}

## Tables

{{< kotlin file="boxoffice.kt" region="tables" >}}

- **Your migrations create the tables:** the SQL for each `TableName` is in [Schema](/ecosystem/aether/reference/fanbelt/storage/#schema). Fanbelt never creates schema.
- **The `Tables` you're handed is bound to one tenant.** Code can't choose another. It can read which one it is: `tables.tenant` in a domain, and `ctx.tenant` in a [rule or derived state](/ecosystem/aether/reference/fanbelt/features/#states).
- A `Table` has `page`, `count`, `get`, `first(where, order)`, `insert`, `update`, `delete(id)` and `delete(where)`, which deletes the rows that match: `delete(everything())` deletes them all.
- **A write may run more than once,** so make no external calls with side effects inside one. A [state](/ecosystem/aether/reference/fanbelt/features/#states)'s read is read-only; writing from it fails.

### Reading: `page`

{{< kotlin file="paging.kt" region="page" >}}

- `page(where, order, after, limit)` returns `Rows(items, next)`. With a `limit`, `next` is a `Cursor` when there's more.
- **Filters:** `eq`, `neq`, `oneOf` and `contains` (case-insensitive substring), combined with `and` and `or`. They work on strings, numbers, booleans, value types and null. Reach inside a nested class with `/`: `(Order::address / Address::city) eq city`.
- **Ranges:** `gt`, `lt` and `between(low, high)` (up to but not including `high`), on a field that sorts: `Booking::expiresAt.between(from, to)`. A missing or null field never matches.
- **Order:** `Oldest` (the default), `Newest`, or `ascending(field)` / `descending(field)`. A field order takes a `limit` but has no cursor: it's for "the top N".
- **How fields sort:** numbers and times as you'd expect, value types as what they wrap, and text by code point, so upper case comes before lower (`"Zebra" < "apple"`). A `ZonedDateTime` doesn't sort as a time, so store an `Instant` or `OffsetDateTime` instead.
- **Cursors** are safe to put in a URL (`shows?before={cursor}`). A cursor marks the next page, not "everything up to here": with [`KeyLocking`](/ecosystem/aether/reference/fanbelt/storage/#choices) on Postgres, a row can commit after one written later, so fetching "everything since" a saved cursor can miss rows.
- **Field names:** a field takes its name from its Kotlin property, so `@Json(name = …)` doesn't rename it. A field you filter, range or order on needs a name you can write without backticks.
- **Indexes:** every filtered field needs an index ([production](/howto/run_fanbelt_in_production/#production)). On Postgres, no index serves an `Instant` or `OffsetDateTime` range or sort, so use `Newest` for "latest first".

## The domain class

The domain class holds your queries and changes over the tables. A new one is built for each transaction. It never checks permissions, publishes or names a state, and it takes `Random` and `Clock` from its constructor.

{{< kotlin file="boxoffice.kt" region="domain" >}}
