---
title: "Live Apps with Fanbelt Part 5: The app"
description: Wiring the app, running background jobs, and testing at three depths
weight: 5
series: Live Apps with Fanbelt
---

The outer ring: what the features run on, the work they leave for later, and the node that serves it all.

## Step 18. The app

**Runtime and infrastructure in, a node out.** One function wires everything:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/App.kt" region="app" >}}

- **`AppRuntime`** is everything with side effects: the clock, randomness, the scheduler, the events sink, outbound HTTP and OpenTelemetry. Tests pass a `TestRuntime`.
- **`AppInfra`** is storage, the bus and presence, shared by every feature; each defaults to in memory.
- **`workspace.routes(…)`** mounts a theatre's pages and routes under `/theatres/{theatre}`. `Theatres(boxOffice)` is the app's tenancy: `theatres.open(infra, …)` creates a theatre and runs in it to add its shows, and a delete removes the theatre and every row of its. `App` creates none.
- **`Node`** is the handler, traced and metered with the runtime's OpenTelemetry and compressed, plus everything with background work: the infra, then the jobs it runs, then any `work` of your own. `node.asServer(…).start()` starts them, then serves; `stop()` reverses it.
- **The wrapping is yours.** An event per request, the viewer cookie, auth and health checks are ordinary http4k filters around it.

`main` picks the runtime, the infrastructure and the starting data: here, storage in memory with one theatre, and a fake payment provider over HTTP. It creates the theatre through the app's tenancy, on the infra it gives to `App`, once the node has started. Tests pass test ones.

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/main.kt" region="main" >}}

### Many nodes

**Swap in a shared bus and presence.** To run several nodes behind any load balancer, with no sticky sessions, `main` gives `AppInfra` a shared transport and presence backend. The features, the pages and `App` don't change. The [features example](https://github.com/http4k/fanbelt-examples/tree/master/features)'s `runDistributed` keeps storage in Postgres, with Redis for the bus and presence:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/features/distributed.kt" region="infra" >}}

- **The bus becomes a backplane.** Each node tells the others which topics changed: names only, no data. If a message is lost, it's caught up: every view re-reads every five minutes (`FANBELT_BACKPLANE_HEAL`), and sends nothing if nothing changed.
- **Presence leases live in shared storage,** so a dead node's viewers expire.
- **`AppInfra` builds storage from the app's runtime,** with whatever the app added to them, so SQL storage reports to the same place as everything else.
- **Each comes from its technology's module** (`postgres`, `redis`, `exposed`), imported only by `main`. Postgres can carry the bus and presence too: `PostgresTransport`, and `presence()` from the same `ExposedBackend` as storage.

**You have:** a runnable app: `./gradlew :http4k-fanbelt-examples-boxoffice:run`.

## Step 19. Jobs

**A job is work on one key, done outside any transaction.** Payment is the box office's job: checkout records a `Pending` order, and a job charges the card for that order and records what happened.

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/OrdersFeature.kt" region="job" >}}

- **It's declared per key,** a value type given by its factory, here `job(OrderId)`. Its body gets the tenant's `scope` and the key, and reads the current order itself: the job has nothing to do unless it's still `Pending`.
- **An operation that makes work names the key,** with `charge.topic(order.id)` in its `Changes`, as checkout does. That records the key in the tenant's `fanbelt_jobs` table, in checkout's own transaction, and the job runs at once.
- **It records what happened through operations, as `System`,** so pages update like any other change. `take` executes `paid` or `declined`, or throws when the provider fails.
- **It's done when the body returns,** and the key's row is deleted. A body that throws is reported as `JobFailed`, and runs again a second later. The box office retries forever; an app that wants to give up records its attempts in its domain and stops.
- **Work survives a restart.** As a node starts, when its bus reconnects, and once per heal, `Jobs` runs every recorded key.

**Every node hears the wake, and one runs the key.** Each run takes a lock on the job, tenant and key. A node that can't take it leaves the key to the node that has it. Postgres storage takes the lock in Postgres, so it holds across nodes.

**So a charge can happen twice,** when a node charges and dies before the row is deleted. Make the outside call idempotent: here the provider is sent the order's id. And read the current state first: a body can run on an order that's already paid.

**The lock keeps other runners away, not other writers.** Operations never take it, so a fan can change an order while its charge is with the provider, and the operation that records the result decides from the order as it is then. When the app should show that a charge is under way, it records that as a fact ([showing work in progress](/howto/integrate_fanbelt_with_other_systems/#showing-work-in-progress)).

Pass `orders.charge` to the `Node`: `Node(app, infra, orders.charge)`. A worker process can run it alone, with the same storage and bus, while the web nodes leave it out. On SQL storage, create the `fanbelt_jobs` table in your migrations ([the SQL](/ecosystem/aether/reference/fanbelt/reference/#schema)). In tests, `tenant.runs(orders.charge)` runs a named job before `execute` returns, and its retries as the clock ticks.

## Step 20. One test, three depths

**Write the tests as a contract:** an interface of what a fan does and sees, and the scenarios written against it. Each area of the app gets its own contract interface, and the app's contract extends them all, so a test class runs everything by implementing one interface and naming its driver:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeDriver.kt" region="fan" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/SeatingContract.kt" region="contract" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/CheckoutContract.kt" region="contract" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeContract.kt" region="contract" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeDomainTest.kt" region="test" >}}

- **Contracts are interfaces, not classes.** A scenario is a `@Test` default method, and the one abstract member is `val driver`. Split by area of the app (seating, checkout), one file each, so a contract stays small enough to read.
- **Contracts and drivers' interfaces live in `testFixtures`.** The tests that implement them, and the drivers themselves, stay in `test`.
- **Ann acts, and Bob, already watching, sees.** Checking through the person who acted proves nothing about everyone else.
- **`watches` matters even with no page,** because a test tenant only catches a missing publish for a state it has read before. From then on, any step that changes it without publishing fails.
- **The domain driver reads what the regions show:** the same states, with the same keys. A driver that reads a convenience state instead leaves the region's own state unchecked.
- **A missed publish is a missing scenario.** Topics are named by hand in `Changes`; the contract is what proves them. Specify what everyone else sees after each change, and the tests say which topics an operation forgot.
- **`eventually { }`** retries a check until it passes. Only the real browser needs it; it passes first time everywhere else.

Each driver runs the contract at a different depth:

- **The features:** a test tenant (step 10). No HTTP; fast, and catches a missing publish.
- **The app:** the real `App` in memory, with an emulated browser. `node.handler.toHttpHandler().asFanbeltWebDriver(scheduler)`, from `testing`, runs `data-init`, follows `@post` and `@get`, holds the stream open and morphs in patches, and a `TestScheduler` drives every redraw: no server and no sleeps.
- **A real browser:** the app served and driven by Playwright (`Http4kBrowser`, from `http4k-testing-playwright`), for what only a browser shows, such as morphing and disconnects.

**A button the page hides is `Unavailable`.** Release on someone else's seat has no button, and a user can't tell a 403 from a 404 by looking, so the UI drivers return `Unavailable` and the contract asserts `refusedAs(Denied)`. The domain driver never answers `Unavailable`, so it must give the exact `Denied`: the rule, the security boundary, is proven there, and every route runs the same rule.

**An app's contract runs on one node.** Changes reaching viewers on other nodes, and a node dying with its viewers, are fanbelt's job, and fanbelt's own tests prove them over `InMemoryCluster`, from `testing`. Reach for it only to test something your app adds across nodes.

**See how a change spreads.** Every step of a change is an event: the operation and its outcome, each topic published, each region re-read and each browser patched. `MarbleEvents`, from `testing`, draws a scenario's steps as one lane each:

```
ann reserve @nyc             -✓--------------------------------------
bob reserve @nyc             -----------------------✗----------------
bookings:Midnight Owls @nyc  ---●------------------------------------
#seats(Midnight Owls) @nyc   ---------●------------------------------
#basket(bob) @nyc            -----------------○----------------------
bob #seats @nyc              ---------------------●------------------
```

A contract says what each person ends up seeing; a marble shows how the app got there. Read one when a test fails, to see who was sent what and why. Read one when a page redraws too often: a `○` is a read that found nothing new, and a lane you didn't expect is a topic that reaches too far. See [Recipe: marble traces](/howto/observe_a_fanbelt_app/#marble-traces) for setting it up.

## Step 21. Running it for real

Your migrations create the schema. Database storage needs a JSON object that registers every stored value type. Every failure and recovery is a typed event on `events`, to build health checks from. The checklist, including poolers, proxies and locking for a busy tenant, is in [Recipe: production](/howto/run_fanbelt_in_production/#production).

## What a change costs

A publish costs one read for each key that watches it, on each node, and then a render for each viewer whose view differs. Re-rendering a whole region is cheap; what makes an app slow is the shape of its states:

- **A model is bounded by its key.** A window of notes reads its window, not the whole board: [watch coarse, read narrow](/howto/build_live_ui_with_fanbelt/#watch-coarse-read-narrow).
- **Keep shared and per-viewer apart.** An attribute of a shared row (who reserved a seat, who owns a room) goes in the shared model, and the view picks by viewer. A highlight goes in a small overlay region (step 16). Only data that differs per viewer gets a per-viewer key.
- **A state with no key that everyone watches must be cheap.** Don't gather every member's view of the tenant into one: key it per member, so it's read again only when what that member sees changes.
- **Arriving touches only the one arriving.** A stream that writes as it opens or closes publishes to everyone watching what it wrote, and reconnects and deploys multiply it. Entering a room marks it seen, and that changes only the viewer's own `seen`.
- **Every filtered field has an index, and every list read a limit.**

---

## What Fanbelt does not do

- **No client state.** No store, no cache, no optimistic UI. Rich widgets can be islands, web components fed by attributes, but nothing on the client owns state: see [Recipe: islands](/howto/build_live_ui_with_fanbelt/#islands).
- **No sync protocol.** No event payloads, no CRDTs. Topics name what to re-read.
- **No API to design.** Pages post what the user did and receive HTML.
- **No auth or policy.** Those are your app's, wired with ordinary http4k.

## Every app has the same shape

Every example keeps the same parts in the same places, so you can find anything in any of them. The folders follow the rings:

```
boxoffice/
  main.kt     picks the technology and the starting data        step 18
  App.kt      wires the parts together, and nothing else        step 18
  domain/     values, rows, read models, the actor              steps 1–4
  store/      tables, the list of tenants, JSON for stored rows steps 2, 18
  feature/    domain classes, features and their jobs           steps 3–9, 19
  view/       view models and signals                           steps 13–16
  web/        pages, regions, routes, lenses, the viewer cookie steps 12–16
  fakes/      stand-ins for outside systems                     step 19
```

- **Dependencies point inward.** `store` and `view` use `domain`, `feature` uses `store`, and `web` uses them all. Nothing in `domain` knows about pages.
- **A page has two halves with one name.** `web/ShowPage.kt` builds the page from its regions, and `view.ShowPageView`, with `ShowPageView.hbs` beside it in resources, is what it renders.
- **Contracts live in `testFixtures`.** `*Contract` interfaces are the scenarios, one per area, composed into the app's contract, beside the `*Driver` interfaces they are written against. `test` holds the drivers and the classes that run the contract through each.

It's a convention, not a rule: Fanbelt doesn't look at your folders.

## Where to next

- **[The reference](/ecosystem/aether/reference/fanbelt/reference/)** has the API of each concept, the production checklist and the limitations.
- **[The how-to guides](/howto/)** have common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/).
- **The examples** are each self-contained:
  - [boxoffice](https://github.com/http4k/fanbelt-examples/tree/master/boxoffice): this tutorial;
  - [todo](https://github.com/http4k/fanbelt-examples/tree/master/todo): the smallest app, in memory, with lists created by a tenancy, `TodoLists`, with starter todos. It also runs on Postgres with its todos in its own SQL table, in raw JDBC (`runSql`, with `DATABASE_URL` set);
  - [features](https://github.com/http4k/fanbelt-examples/tree/master/features): a software team's project space, with one small tool per pattern the [reference](/ecosystem/aether/reference/fanbelt/reference/) and [how-to guides](/howto/) quote: a planning sheet with live cursors and a CSV download, rooms to talk in with private access, visits and a job, a noticeboard that grows, CI builds posted by webhook, and a status read from another service. It also starts two nodes in one process (`runCluster`), and runs over Postgres with Redis (`runDistributed`);
  - [sl4k](https://github.com/http4k/fanbelt-examples/tree/master/sl4k): a team chat with everything at once.

### The concepts, in the order you met them

| Step | Concept | Library type (module, if not `core`) |
|---|---|---|
| – | Tenants | `Workspace`, `Scope` |
| – | Modules (Setting up) | `core`, adapters, `testing` |
| 1 | Values | values4k |
| 2 | Rows and tables | `Identified`, `Tables`, `Table`, `Rows`, `Cursor` |
| 3 | Domain class | (yours) |
| 4 | Features and actors | `Feature` |
| 5 | States and topics | `StoredState` |
| 6 | Derived states | `derived`, `ctx.read`, `ctx.watch`, `ctx.stale` |
| 7 | Presence | `PresenceState`, `join`, `carry` |
| 8 | Rules | `rule`, `Allowed`, `Rejected`, `Denied`, `Hidden` |
| 9 | Operations and their outcomes | `Operation`, `Changes`, `Rejected`, `FieldName.check` |
| 10 | Testing without HTTP | `TestTenant`, `Verdict` (`testing`) |
| 12 | Routes | `workspace.execute(operation, actor, input)`, `Workspace` |
| 13 | Regions, keys and absence | `Region`, keys from lenses, nullable models, `fallback`, `RedrawFailed` |
| 14 | Pages | `Page`, `Layout`, `Viewing`, `PageShell` |
| 15 | Who's watching | `Viewing`'s connect lambda, `subject` |
| 16 | Per-viewer detail | the view function, viewer-keyed regions |
| 18 | The app, and many nodes | `AppRuntime`, `AppInfra`, `Node`, `Transport`, `PostgresTransport` (`postgres`), `RedisTransport` (`redis`) |
| 19 | Jobs | `job`, `topic(key)`, `Jobs`, the storage's `locks` |
| 20 | Contract tests, and marbles | `browser`, `newPage(cookie)`, `InMemoryCluster`, `MarbleEvents` (`testing`) |
