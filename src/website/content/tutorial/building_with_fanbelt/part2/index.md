---
title: "Live Apps with Fanbelt Part 2: The domain"
description: Values, rows and tables, and the domain class of the box office
weight: 2
series: Live Apps with Fanbelt
---

Start at the centre: the values, the rows and your logic. None of it depends on Fanbelt's web side, and most of it doesn't depend on Fanbelt at all.

## Step 1. Values

**Every id and name is a type.** A value type validates its own shape, so "12F" can never become a `SeatRef`, and nothing downstream handles raw text. Fanbelt uses [values4k](https://github.com/fork-handles/forkhandles/tree/trunk/values4k):

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/domain/show.kt" region="values" >}}

A `SeatRef` only says that "F12" is well formed. Whether a show *has* an F12 is the domain's question (step 9). `ShowSeat` is the seat at a show, a value type built from the two so it can be a row's id, and most of the box office works on it.

**You have:** a vocabulary that can't hold an invalid value.

## Step 2. Rows and tables

**Rows are data classes; tables are typed handles to them.** A row knows its id:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/domain/show.kt" region="rows" >}}

A booking is identified by the seat at the show, a `ShowSeat` value type, and keeps its `show` beside it to filter on. It's reserved by a fan until it expires, or sold once it has an order.

You don't write SQL. Fanbelt stores every row as a JSON document, and you name the tables in a **tables object**:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/store/BoxOfficeTables.kt" region="tables" >}}

The `tables` handed in are locked to one theatre: they can't see another's rows, so your code never names one.

A `Table<ID, T>` has `get`, `insert`, `update`, `delete`, `count`, and one query, `page`:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOffice.kt" region="page" >}}

The filter runs in the database; `eq` and the others are in the [reference](/ecosystem/aether/reference/fanbelt/reference/#reading-page). A page with a limit comes with a cursor for the next. When documents don't fit, say for joins or aggregates, use your own SQL tables in the same transaction: see [Recipe: your own SQL tables](/howto/run_fanbelt_in_production/#your-own-sql-tables).

**You have:** typed access to storage.

## Step 3. The domain class

**The domain class is your logic over your rows.** It's built for each transaction, from that transaction's tables:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOffice.kt" region="domain" >}}

Three rules:

- **No HTTP, no permissions, no publishing.** It works on rows.
- **Time and randomness are injected.** It takes a `Clock` (and a `Random` when it makes ids, with `ShowId.random(random)`), never `Clock.systemUTC()` or `UUID.randomUUID()`, so tests can move time and repeat themselves.
- **A transaction may run more than once,** so there are no outside calls with side effects here. Payment is taken by a job (step 19).

**You have:** the business rules, in a plain class.
