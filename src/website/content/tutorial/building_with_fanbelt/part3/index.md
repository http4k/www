---
title: "Live Apps with Fanbelt Part 3: The feature"
description: States, presence, rules and operations, tested with no HTTP
weight: 3
series: Live Apps with Fanbelt
---

One ring out: what people can see and do with that domain. There's still no web, and everything here runs in a test with no server.

## Step 4. The feature, and who acts

**A feature is one area of the app: what people can see and do.** First, say who acts:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/domain/show.kt" region="actor" >}}

Not every actor is a person: a fan reserves seats, and the job that takes payment acts as `System`. Then declare the feature, with a function that builds its domain for each transaction:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="feature" >}}

The box office is a class because its domain needs a `Clock` and a `Random`. A feature whose domain needs nothing can be an `object`. The box office has a second feature, orders, which reads the box office's states and builds on it: see [several features](/ecosystem/aether/reference/fanbelt/reference/#several-features).

**You have:** an empty feature, ready for what people see, who may act, and what they do.

## Step 5. States

**A state is a named read, and its name is its topic.** It's what part of a page shows:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="states" >}}

`shows.topic()` is the topic "shows": the name an operation uses to say this state changed. Most states take a key, so `bookings.topic(id)` is "bookings:<id>", and a reservation on show A redraws show A and no other.

**You have:** what people can see, by name.

## Step 6. Derived states

**A derived state is built from other states, in one snapshot.** The seat map needs the show's layout and the bookings still held:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="seatMap" >}}

- **`ctx.read(bookings, id)` takes on the bookings' topic,** so when the bookings change, so does the seat map.
- **`ctx.stale` re-reads it when a reservation lapses.** Nobody acts when that happens; time just passes.
- **With no such show, the seat map is `null`,** and the page shows that (step 13).

The rest of `ctx` is in [states](/ecosystem/aether/reference/fanbelt/reference/#states).

**You have:** composite views that can't drift from their sources.

## Step 7. Presence

**Presence is who's here, while their page is open.** It's the third kind of state:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="presence" >}}

Read it like any other state. A page joins it as it connects (step 15), and joining and leaving publish like any change. The show's header, how many seats are left and who is watching, is a derived state over the seat map and presence:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="header" >}}

**You have:** what people can see: what's stored, what's built from it, and who's here.

## Step 8. Rules: who may act

**A rule decides who may do something, and hands down what it found.** It answers `Allowed(found)`, or refuses:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="rules" >}}

(`seatField` is `FieldName.of("seat")`, the field the page shows an error against.)

- **`fan` finds an `Actor.Fan`,** and `yourBooking` builds on it with `flatMap` to find the booking, so whatever it guards needn't load it again.
- **`Rejected` carries a reason the page shows.** `Denied` (403) and `Hidden` (404) show nothing.
- **Rules are the security boundary.** Anyone can send the POST by hand, so refuse in the rule, and let the page hide the button.

The same rule guards an operation (next), a page (step 14) and a route that only reads, so they can't disagree. See [rules](/ecosystem/aether/reference/fanbelt/reference/#rules), and [who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page) for roles.

**You have:** who may act, decided in one place.

## Step 9. Operations: one block, in a transaction

**An operation is a change.** It names its rule, and is given the domain, the actor, a typed input and what the rule found:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="reserve" >}}

- **If `fan` refuses, the block never runs,** and the refusal is the operation's answer.
- **`Changes.of(…)` names what changed,** and is published after commit. A topic carries no data: whoever hears it re-reads the state.
- **It runs in one transaction with its rule,** so nothing can change between the check and the write.

Ann and Bob click F12 at the same moment. A tenant's writes don't interleave, so whichever runs second sees the first reservation, and is told "Someone just took F12".

The outcomes, and checking input that arrives as text, are in [operations](/ecosystem/aether/reference/fanbelt/reference/#operations).

**You have:** what people can do, with refusals they can understand.

## Step 10. Test it, with no HTTP

**A test tenant is the app, minus HTTP.** The feature has no web dependency, so the `testing` module's `TestTenant` drives it directly:

{{< kotlin file="TestTenantTest.kt" region="tenant" >}}

The storage, bus and presence are real, in memory. The clock and randomness are under the test's control. And the tenant checks every state the test has read: if a value changes and none of its topics was published, the next step fails. The likeliest bug in this design is a change that doesn't say what changed, and this catches it in milliseconds. See [testing](/ecosystem/aether/reference/fanbelt/reference/#testing).

**You have:** fast tests of every behaviour, including "everyone watching sees it".
