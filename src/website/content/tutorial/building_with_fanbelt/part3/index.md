---
title: "Live Apps with Fanbelt Part 3: The feature"
description: States, presence, rules and operations, tested with no HTTP
weight: 3
series: Live Apps with Fanbelt
---

One ring out: what people can see and do with that domain. There's still no web, and everything here runs in a test with no server.

## Step 4. The feature, and who acts

**A feature is one area of the app: what people can see and do.** It owns its domain, built for each transaction, and declares who acts:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/domain/show.kt" region="actor" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="feature" >}}

- **The function builds the domain for each transaction.** The feature is a class because its domain needs a `Clock` and a `Random`, which the app hands it. A feature whose domain needs nothing can be an `object`.
- **The actor is whoever is acting, and not every actor is a person.** A fan reserves seats; the job that takes payment acts as `System`. A feature with nobody to tell apart (the [todo example](https://github.com/http4k/fanbelt-examples/tree/master/todo)) uses `Unit`, and then nothing passes an actor at all.
- **An app can have several, which build on each other one way.** Orders turns reservations into paid tickets: it's given the box office and reads its states, and the box office doesn't know it exists. Features share the tenant's tables, so checkout writes the order and marks its seats sold in one transaction.

**You have:** an empty feature, ready for what people see, who may act, and what they do.

## Step 5. States

**A state is a named read, and its name is its topic.** It's what part of a page shows:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="states" >}}

- **It's named after its property.** `shows.topic()` is the topic "shows": the name used to announce that this state changed, and to listen for that.
- **Most states are about one thing, so they take a key.** `bookings.topic(id)` is "bookings:<id>", so the bookings for show A and show B are different topics, and a reservation on one redraws only that one. A stored state's key is a value type, because it's part of the topic.

These are **stored** states, read from the domain. The other two kinds, derived and presence, come next, and that's all.

**You have:** what people can see, by name.

## Step 6. Derived states

**A derived state is built from other states, in one snapshot.** The seat map needs the show's layout and the bookings still held:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="seatMap" >}}

- **`ctx.read(bookings, id)` reads another state, and takes on its topic:** when the bookings change, so does the seat map. It can read another feature's states too: orders' basket reads the box office's bookings.
- **`ctx.stale` says when it goes stale by the clock.** Nobody acts when a reservation lapses; time just passes. The seat map is read again at the earliest of those moments, with nothing published, and an unchanged model sends nothing.
- **All the reads happen in one transaction,** so the model is a consistent snapshot.
- **`ctx.domain` is an escape hatch** for reads that aren't states, and nothing tracks it. Pair it with a `read`, or `ctx.watch(topic)`, of whatever changes it. Here the show itself never changes, so nothing needs to.
- **Absence is a value.** With no such show, the seat map is `null`, and the page shows that (step 13).

**You have:** composite views that can't drift from their sources.

## Step 7. Presence

**Presence is who's here, while their page is open.** It's the third kind of state:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="presence" >}}

- **Read it like any other state.** `ctx.read(watching, show)` is each viewer and the value they carry, if any, and its topic says when it changed.
- **It isn't an operation:** nothing to validate and no transaction. It's a lease, held while someone's page is open, and joining and leaving publish like any change. A page joins it as it connects (step 15).
- **A member can carry a value,** such as a cursor ([per-viewer, short-lived state](/howto/build_live_ui_with_fanbelt/#per-viewer-short-lived-state)).

The show's header, how many seats are left and who is watching, is a derived state over the seat map and presence:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="header" >}}

**You have:** what people can see: what's stored, what's built from it, and who's here.

## Step 8. Rules: who may act

**A rule decides who may do something, and hands down what it found.** It's given a `ctx`, the actor and a key, and answers `Allowed(found)`, or refuses:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="rules" >}}

(`seatField` is `FieldName.of("seat")`, the field the page shows an error against.)

- **It's named for what it hands down:** `fan` finds an `Actor.Fan`, and `yourBooking` finds the booking, so whatever it guards needn't load it again.
- **Rules build on rules.** `yourBooking` starts from `fan`, and `flatMap` carries on only from `Allowed`, so anyone who isn't a fan stops there.
- **There are three ways to refuse.** `Rejected` carries a reason the page shows, such as having no reservation of that seat. `Denied` means this actor may not, and there's nothing to show them: the page never offers them that button. `Hidden` is a 404, for something they can't know about, so someone else's private thing and a missing thing look alike.
- **Rules are the security boundary.** Hiding a button is a courtesy, not a defence: anyone can send the POST by hand. Every operation, page and route runs its rule on the server, so refuse in the rule and let the page follow.
- **A rule guards whatever names it:** an operation (next), a page (step 14) and a route that only reads (step 12), so they can't disagree. Roles are just conditions on the actor and the data: see [Recipe: who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page).

**You have:** who may act, decided in one place.

## Step 9. Operations: one block, in a transaction

**An operation is a change.** It names its rule, and is given the domain, the actor, a typed input and what the rule found:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="reserve" >}}

- **If `fan` refuses, the block never runs,** and the refusal is the operation's answer. `release` names `yourBooking` instead, and is handed the booking. `operation { … }` with no rule is open to anyone.
- **It ends in one of four ways:** `Changes`, `Rejected`, `Denied` or `Hidden`.
- **It runs in one transaction with its rule,** so nothing can change between the check and the write. It may run more than once, so it makes no outside calls with side effects; a job makes those (step 19).

### Changes: what changed, not how

`Changes.of(topics…)` says it's done and names what changed; `Changes.none()` changes nothing visible.

- **A topic carries no data.** Whoever hears it re-reads the state. Duplicates and reordering do no harm, so there's nothing to version or merge.
- **It's published after commit.** A refusal rolls back, and nothing is published.
- **Only an operation's `Changes` publish.** The domain and the HTTP layer never do.

An operation can also hand a result to its caller, such as the id of what it made: see [Recipe: create, then go there](/howto/build_live_ui_with_fanbelt/#create-then-go-there).

### Two fans, one seat

Ann and Bob click F12 at the same moment. A tenant's writes don't interleave, so whichever runs second sees the first reservation, and is told "Someone just took F12".

Input that arrives as text is checked the same way: `FieldName.check` turns it into a value type, or a `Rejected` on that field ([reference](/ecosystem/aether/reference/fanbelt/reference/#operations)).

**You have:** what people can do, with refusals they can understand.

## Step 10. Test it, with no HTTP

**A test tenant is the app, minus HTTP.** The feature has no web dependency, so the `testing` module's `TestTenant` drives it directly:

{{< kotlin file="TestTenantTest.kt" region="tenant" >}}

- **Real:** the storage, bus and presence a node runs, in memory, for one tenant, and as many features as you give it.
- **Controlled:** the clock, randomness and outbound HTTP (`TestTenant(TestRuntime(http = …))`). Jobs you give it run when an operation names them, and again as the clock moves.
- **Watching:** the tenant's `read` remembers each state's value and the topics it read. If the value changes and none of those topics was published, the next read fails.

The likeliest bug in this design is a change that doesn't say what changed, and this catches it in milliseconds. Step 20 runs the same scenarios through a browser.

**You have:** fast tests of every behaviour, including "everyone watching sees it".
