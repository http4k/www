---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Features"
linkTitle: "Features"
description: "States, operations and rules: what people can see and do."
weight: 3
---

A feature is the states, rules and operations of one area of the app, over its domain. The examples on this page are from a box office, where fans reserve seats at shows. `BoxOfficeFeature` is a `Feature<BoxOffice, Actor>`: its domain class is `BoxOffice`, and its actor is whoever acts:

{{< kotlin file="boxoffice.kt" region="actor" >}}

It declares its states, its presence, its rules and its operations:

{{< kotlin file="boxoffice.kt" region="states" >}}

{{< kotlin file="boxoffice.kt" region="presence" >}}

{{< kotlin file="boxoffice.kt" region="rules" >}}

{{< kotlin file="boxoffice.kt" region="reserve" >}}

## States

A state is named after its property, and that name is its topic. A value of `null` means its subject doesn't exist.

- **Stored:** `by state { domain -> … }` or `by state(Keys) { domain, key -> … }`, where `Keys` is the key's value factory. A key that becomes a topic (a stored state's, a presence's, a job's) is given by its factory, which shows it the same way in each; a key that never leaves the process (a derived state's, a rule's, a visit's) is typed in the lambda. `bookings.topic(id)` is its topic, for `Changes.of(…)`; with no key, `shows.topic()`. **Gotcha:** every feature in a tenant shares one set of topics, so give states different names across features. Two states called `list` would redraw each other's regions.
- **Presence:** `by presence(Members, Keys)` is who's here, read as a map (take `.keys`). `scope.join(watching, fan, show)` returns a lease; close it to leave. `by presence(Members)` has no key. Joining and leaving publish, so operations never do.
- **Presence carrying a value:** `by presence(Members, carrying = SeatRef)`, or per key `presence(Members, Keys, carrying = SeatRef)`, where `SeatRef` is a value type, read as `Map<Member, SeatRef?>`. Here, each fan could carry the seat they are looking at. Carry one with `scope.carry(looking, actor, key, value)`, or bind it to a route: `workspace.carry(looking, actor) { seat(it) }`. Only someone present can carry a value: anyone else's post answers 404 and is reported as `CarryRefused`, with the presence, who and the key. The value goes when the member's last lease ends. See [Recipe: per-viewer, short-lived state](/howto/build_live_ui_with_fanbelt/#per-viewer-short-lived-state).
- **Derived:** `by derived { ctx, key -> … ctx.read(a, key) … }` reads other states, in one transaction; with no key, `by derived { ctx -> … }`.

**A derived state's block** gets a `ctx` (a `StateContext`) and the key; a rule's gets `ctx`, the actor and the key:

- `ctx.read(state, key)` reads any state, and takes on its topics.
- `ctx.watch(topic)` adds a topic that isn't a state.
- `ctx.stale(at = instant)` re-reads at that moment, with nothing published.
- `ctx.tenant` is the tenant being read, for asking a service outside the app ([recipe](/howto/integrate_fanbelt_with_other_systems/#reading-from-another-system)).
- `ctx.domain` reads what isn't a state. Nothing tracks it, so pair it with a `ctx.read` or `ctx.watch`.

## Operations

{{< kotlin file="boxoffice.kt" region="release" >}}

{{< kotlin file="operations.kt" region="clear" >}}

The first form takes a rule keyed on its whole input: `release` names `yourBooking`, and its input, the `ShowSeat`, is the key. The second form takes no input, guarded by a rule on the actor alone. Here, a fan clears their own wishlist.

An operation runs in one write transaction, which never interleaves with the tenant's other writes, and ends in one of four outcomes:

- **`Changes`:** accepted. `Changes.of(topic)`, `Changes.of(setOf(a, b), result)` or `Changes.none()`. Topics publish only after commit. The optional `result` goes back to the caller.
- **`Rejected(field, message)`:** the input or current state won't do. It is shown on that field, to this viewer only.
- **`Denied`:** not allowed, a 403.
- **`Hidden`:** as far as you know, it doesn't exist, a 404.

A refusal rolls back everything written before it, and nothing publishes.

**Checking input.** `FieldName.check(Values, raw, message)` (or `check<SomeEnum>`) turns input into a value or a `Rejected`; `zip` keeps every error, and `.orElse { return@operation it }` ends the operation. Keep typed text in a String signal: a typed signal that doesn't parse is a 400, not a field error.

Here, scheduling a show checks its title and its hall:

{{< kotlin file="boxoffice.kt" region="check" >}}

**Rules are the security boundary.** A hidden button protects nothing; the rule on the server does. Every operation, page and route runs its rule.

**Gotcha:** a race is not a permission. Something gone since the page rendered is `Rejected` by a rule, with a reason the viewer sees. Only "not yours" is `Denied`.

## Rules

A rule decides who may do something. Operations, pages and routes share it. It answers `Allowed(found)`, or refuses with the same outcome an operation would: `Hidden`, `Denied` or `Rejected(field, message)`:

{{< kotlin file="boxoffice.kt" region="rules" >}}

{{< kotlin file="boxoffice.kt" region="release" >}}

- **An operation names its rule** and how to get the key from its input, `operation(yourBooking, Release::pick)`, or just the rule when the input is the key, `operation(yourBooking)`. The block gets what the rule found. `operation { … }` with no rule is open.
- **A rule with no key narrows the actor:** `val fan by rule { ctx, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }`, then `operation(fan) { boxOffice, actor, pick: ShowSeat, fan -> … }`.
- **Rules build on rules** with `flatMap`, which carries on from `Allowed` and may refuse: `yourBooking` starts with `ctx.read(fan, actor).flatMap { fan -> … }`. `map` changes what was found without refusing.
- **A rule is a state,** so other rules and states can read it: `ctx.read(rule, actor, key)`, or `ctx.read(rule, actor)` for a rule with no key, and `tenant.read(rule, actor, key)` in a test.
- **Pages and routes name rules too:** `Viewing(actor, key, rule)` guards a page. A route that reads state binds a rule as its handler, with the actor and key worked out from the request as for a page: `workspace.read(boxOffice.yourBooking, asFan, showSeat) { booking, pick -> … }`, or `workspace.read(boxOffice.fan, asFan) { fan -> … }` for a rule with no key. Here, `asFan` and `showSeat` work the actor and the key out from the request. The handler gets what the rule found, then the actor and the key if it names them, in the order a region's view gets them: `{ found -> }`, `{ found, actor -> }` for a rule with no key, `{ found, key -> }` and `{ found, actor, key -> }`. It never gets the request: anything else it needs belongs in the rule's key. A refusal answers 403 (404 for `Hidden`), and a key that doesn't parse answers 400. See [Recipe: who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page).
- **Refusals are reported** as `OperationRefused` on `events`, with the operation, the actor, the key the rule was checked on and the rule; a value carried by someone not present, as `CarryRefused`, with the presence, the actor and the key. A page or a `workspace.read` route its rule refuses reports `PageRefused` or `ReadRefused`, with the rule, the actor and the key. The actor and key are held as they are, and the key is `null` when there is none, as in `Redrawn`. So the event log shows who is sending what they shouldn't, and about what. Events name what they're about by its type: an operation by `OperationName`, a visit by `VisitName`, a rule or presence by `StateName`, a job by `JobName` and a region by `RegionId`.
- **Gotcha:** a rule an operation uses can't read presence. It fails rather than seeing nobody.

## Driving it directly

`scope.execute(boxOffice.reserve, Actor.Fan(ann), ShowSeat(show, a1))` returns the operation's `Outcome` once it has committed and published. `scope.read(boxOffice.shows)` and `scope.read(boxOffice.seatMap, show)` read states. Background workers and webhooks work this way, with no HTTP.

## Several features

An app holds any number of features over the same storage, bus and presence. A feature is given the features it reads, so dependencies run one way. Here, `OrdersFeature` is given `BoxOfficeFeature`:

{{< kotlin file="orders.kt" region="orders" >}}

A derived state can read any feature's states.

- **An operation can't run another feature's operation.** When one change spans two features, one feature's domain writes it over the tenant's shared tables, and its `Changes` names both features' topics. `checkout` marks the fan's bookings as ordered, so it names the box office's `bookings` topic as well as its own `tickets`.
- **A feature has one actor type.** Changes made by someone else, such as the system recording what a job did, either go in a feature with its own actor, or get a case in the app's actor type, as `Actor.System` does here.
- **An operation that makes work for a job must be able to see the job.** If the job's feature builds on the operation's, flip the dependency: give the operation's feature the job's feature.
