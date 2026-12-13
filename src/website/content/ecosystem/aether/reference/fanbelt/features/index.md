---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Features"
linkTitle: "Features"
description: "States, rules, operations and visits: what people can see and do."
weight: 3
---

A feature holds the states, rules, operations and visits for one area of the app, over that area's domain. The examples come from the box office, where fans reserve seats at shows. `BoxOfficeFeature` is a `Feature<BoxOffice, Actor>`: its domain class is `BoxOffice`, and its actor is a fan or the system:

{{< kotlin file="boxoffice.kt" region="actor" >}}

## States

A state is named after its property, and that name is its topic. A value of `null` means its subject doesn't exist.

{{< kotlin file="boxoffice.kt" region="states" >}}

- **Stored:** `by state { domain -> … }` or `by state(Keys) { domain, key -> … }`, where `Keys` is the key's value factory. `bookings.topic(id)` is its topic, for `Changes.of(…)`. With no key, use `shows.topic()`.
- **Derived:** `by derived { ctx, key -> … ctx.read(a, key) … }` reads other states, in one transaction; with no key, `by derived { ctx -> … }`.
- **Keys:** a key that becomes part of a topic (on a stored state, a presence or a job) comes from its value factory, so it looks the same everywhere. A key that never leaves the process (on a derived state, a rule or a visit) is a typed lambda parameter.
- **Gotcha: state names are shared.** Every feature in a tenant shares one set of topics, so give states different names across features. Two states called `list` would redraw each other's regions.

**A derived state's block** gets a `ctx` (a `StateContext`) and the key. A [rule](#rules)'s block gets the same `ctx`, the actor and the key:

- `ctx.read(state, key)` reads any state, and takes on its topics.
- `ctx.watch(topic)` adds a topic that isn't a state.
- `ctx.stale(at = instant)` re-reads at that moment, with nothing published.
- `ctx.tenant` is the tenant being read, for asking a service outside the app ([recipe](/howto/integrate_fanbelt_with_other_systems/#reading-from-another-system)).
- `ctx.domain` reads what isn't a state. Nothing tracks it, so pair it with a `ctx.read` or `ctx.watch`.

### Presence

A presence is a state of who's here:

{{< kotlin file="boxoffice.kt" region="presence" >}}

- **Presence:** `by presence(Members, Keys)` is who's here, read as a map (take `.keys`). `scope.join(watching, fan, show)` returns a lease; close it to leave. `by presence(Members)` has no key. Joining and leaving publish on their own, so an operation never publishes presence.
- **Presence carrying a value:** `by presence(Members, carrying = SeatRef)`, or `presence(Members, Keys, carrying = SeatRef)` per key, where `SeatRef` is a value type. It reads as `Map<Member, SeatRef?>`. Here, each fan could carry the seat they're looking at. Carry one with `scope.carry(looking, actor, key, value)`, or bind it to a route: `workspace.carry(looking, actor) { seat(it) }`. Only someone present can carry a value. Anyone else's post answers 404, and the app reports it as `CarryRefused`, with the presence, who and the key. The value goes when the member's last lease ends. See [Recipe: per-viewer, short-lived state](/howto/build_live_ui_with_fanbelt/#per-viewer-short-lived-state).

## Rules

A rule decides who may do something. Operations, visits, pages and routes share it. It answers `Allowed(found)`, or refuses with the same outcome an operation would: `Hidden`, `Denied` or `Rejected(field, message)`:

{{< kotlin file="boxoffice.kt" region="rules" >}}

- **A rule with no key narrows the actor:** `fan` answers `Allowed(actor)` only for a fan, so whatever names it is handed an `Actor.Fan`.
- **Rules build on rules** with `flatMap`, which carries on from `Allowed` and may refuse: `yourBooking` starts with `ctx.read(fan, actor).flatMap { fan -> … }`. `map` changes what was found without refusing.
- **A rule is a state,** so other rules and states can read it: `ctx.read(rule, actor, key)`, or `ctx.read(rule, actor)` for a rule with no key, and `tenant.read(rule, actor, key)` in a test.
- **Pages and routes name rules too:** a page names one in its `Viewing`, and a route that reads state binds one. See [Pages](/ecosystem/aether/reference/fanbelt/pages/#pages) and [One-shot reads](/ecosystem/aether/reference/fanbelt/pages/#one-shot-reads).
- **Refusals are reported** as events, so the event log shows who is sending what they shouldn't, and about what. See [Events](/ecosystem/aether/reference/fanbelt/running/#events).

## Operations

An operation changes data. `reserve` names the `fan` rule, so it runs only for a fan, and its block gets what the rule found:

{{< kotlin file="boxoffice.kt" region="reserve" >}}

{{< kotlin file="boxoffice.kt" region="release" >}}

{{< kotlin file="operations.kt" region="clear" >}}

`release` takes a rule keyed on its whole input: it names `yourBooking`, and its input, the `ShowSeat`, is the key. `clear` takes no input, and a rule on the actor alone guards it: a fan clears their own wishlist.

- **An operation names its rule** and how to get the key from its input, `operation(yourBooking, Release::pick)`, or just the rule when the input is the key, `operation(yourBooking)`. The block gets what the rule found. `operation { … }` with no rule is open.
- **A refused operation is reported** as `OperationRefused`, with the operation, the actor, the key the rule was checked on and the rule.
- **Gotcha:** a rule an operation uses can't read presence. It fails rather than seeing nobody.

An operation runs in one write transaction, which never interleaves with the tenant's other writes, and ends in one of four outcomes:

- **`Changes`:** accepted. `Changes.of(topic)`, `Changes.of(setOf(a, b), result)` or `Changes.none()`. Topics publish only after commit. The optional `result` goes back to the caller.
- **`Rejected(field, message)`:** the input or current state won't do. It is shown on that field, to this viewer only.
- **`Denied`:** not allowed, a 403.
- **`Hidden`:** as far as you know, it doesn't exist, a 404.

A refusal rolls back everything written before it, and nothing publishes.

**Checking input.** `FieldName.check(Values, raw, message)` (or `check<SomeEnum>`) turns input into a value or a `Rejected`; `zip` keeps every error, and `.orElse { return@operation it }` ends the operation. Here, scheduling a show checks its title and its hall:

{{< kotlin file="boxoffice.kt" region="check" >}}

**Rules are the security boundary.** A hidden button protects nothing; the rule on the server does. Every operation, page and route runs its rule.

**Gotcha:** a race is not a permission. Something gone since the page rendered is `Rejected` by a rule, with a reason the viewer sees. Only "not yours" is `Denied`.

## Visits

A visit says what arriving means, such as watching a show. Its body gets the tenant's [scope](/ecosystem/aether/reference/fanbelt/reference/#where-code-runs), the actor and the input, and returns a `Subscription` that leaving closes. `watch` joins the fan to the show's `watching` presence:

{{< kotlin file="boxoffice.kt" region="watch" >}}

- **A visit can be guarded by a rule,** with the same forms as an operation, and is then handed what the rule found. `watch` needs no `when` on the sealed `Actor`, because the `fan` rule narrowed it.
- **A refusal opens nothing.** A `Denied` or `Hidden` visit is reported as `VisitRefused`, with the visit, the actor, the key and the rule.
- **A visit is a domain fact, not a page's load script.** `watch` means "watching this show" whichever page binds it. A page binds it as its `onConnect`: see [Pages](/ecosystem/aether/reference/fanbelt/pages/#pages).
- **A test opens a visit in the tenant:** `tenant.open(boxOffice.watch, Actor.Fan(ann), show)`. A test that opens the visit for someone the page would refuse is refused too.

## Driving it directly

`scope.execute(boxOffice.reserve, Actor.Fan(ann), ShowSeat(show, a1))` returns the operation's `Outcome` once it has committed and published. `scope.read(boxOffice.shows)` and `scope.read(boxOffice.seatMap, show)` read states. Background workers and webhooks work this way, with no HTTP.

## Several features

An app holds any number of features over the same storage, bus and presence. A feature is given the features it reads, so dependencies run one way. Here, `OrdersFeature` is given `BoxOfficeFeature`:

{{< kotlin file="orders.kt" region="orders" >}}

A derived state can read any feature's states.

- **An operation can't run another feature's operation.** When one change spans two features, one feature's domain writes it over the tenant's shared tables, and its `Changes` names both features' topics. `checkout` marks the fan's bookings as ordered, so it names the box office's `bookings` topic as well as its own `tickets`.
- **A feature has one actor type.** Changes made by someone else, such as the system recording what a job did, either go in a feature with its own actor, or get a case in the app's actor type, as `Actor.System` does here.
- **An operation that makes work for a [job](/ecosystem/aether/reference/fanbelt/jobs/) must be able to see the job.** If the job's feature builds on the operation's, flip the dependency: give the operation's feature the job's feature.
