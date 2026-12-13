---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Running an app"
linkTitle: "Running an app"
description: "Wire an app into a node, and run it in production."
weight: 6
---

An app is one function, `App`, that wires everything together and returns a `Node`. `main` picks the technology and the starting data, and runs it.

## Wiring: `App`

`fun App(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node`.

Here, a box office takes orders and charges each one with a payment job, which [Jobs](/ecosystem/aether/reference/fanbelt/jobs/) covers:

{{< kotlin file="app.kt" region="app" >}}

- **`AppRuntime(clock, random, openTelemetry, events, scheduler, http)`** is everything with side effects. `http` is the outbound client every adapter wraps.
- **Observability:** `openTelemetry` is `GlobalOpenTelemetry` by default. Each event carries the current trace, and each outbound call is traced and reported to `events` as an `HttpEvent.Outgoing`. `events` is `FanbeltEvents(openTelemetry)` by default, which writes each event to stdout as JSON and to OpenTelemetry. See [Events](#events) and [OpenTelemetry](/howto/observe_a_fanbelt_app/#opentelemetry).
- **Decorating:** `withEvents` replaces the events, and `withHttp` replaces the outbound client. Decorate the runtime before you build `AppInfra` from it, so the infra reports through the same events.
- **Scheduling:** `scheduler` is a `FanbeltScheduler`. The default, `VirtualThreadScheduler()`, runs each task on its own virtual thread, so a task that blocks doesn't hold up the others.
- **Tests** pass a `TestRuntime`, whose `TestScheduler` runs work only on `runUntilIdle()` and moves time only on `tick(by)`.
- **`AppInfra(runtime, transport, presenceBackend, env) { runtime -> storage }`**, each defaulting to one node in memory. The last argument builds storage from the runtime:

| Part | Default | Choices |
|---|---|---|
| storage | `InMemoryDocumentStorage()` | SQL on Postgres or MySQL: see [Storage](/ecosystem/aether/reference/fanbelt/storage/) |
| transport | none: one node | Postgres or Redis: see [Backplane](/ecosystem/aether/reference/fanbelt/backplane/) |
| presence | `InMemoryPresenceBackend()` | a SQL database or Redis: see [Backplane](/ecosystem/aether/reference/fanbelt/backplane/) |
| env | empty | the `Environment` that `FanbeltSettings` are read from |

- **`main` picks the technology and the starting data;** `App` creates none, so tests start empty. Here, `main` keeps the data in Postgres and reads the settings from the process's environment:

{{< kotlin file="app.kt" region="main" >}}

- **`Node(app, infra, …jobs, work)`** starts the runtime, the infra, the jobs it runs and then `work`, and stops them in reverse. A node runs only the jobs it's given. See [Jobs](/ecosystem/aether/reference/fanbelt/jobs/).
- **Gotcha:** anything else with background work, such as a worker of your own, goes in the `Node` as `work = listOf(worker)`. Work left out fails on first use.
- **The `Node` traces and meters each request** with `runtime.openTelemetry`, outside every filter of the app's. It reports each HTTP, SSE and WebSocket transaction to `runtime.events` as an `Incoming` event. Inside a request or a job, each operation, read and presence call is a span of its own. See [OpenTelemetry](/howto/observe_a_fanbelt_app/#opentelemetry).
- **The `Node` compresses responses and streams** with Brotli, or with Gzip for a client that doesn't accept Brotli. It compresses HTML, SSE, JSON, plain text, CSS, JavaScript and SVG, and sends other types as they are. A response that already has a `content-encoding` is sent as it is.

## Events

`runtime.events` receives an event for each step a change takes, and for each refusal and failure.

- **Refusals** say who was refused, what they tried, on which key and by which rule: `OperationRefused`, `VisitRefused`, `PageRefused` and `ReadRefused`. A refused carry is `CarryRefused`, with the presence, the actor and the key.
- **Failures** name what failed: `RedrawFailed`, `JobFailed`, `RequestFailed` and `StreamFailed`.
- **Events hold the actor and key as they are.** The key is `null` when there is none, as in `Redrawn`.
- **Events name what they're about by type:** an operation by `OperationName`, a visit by `VisitName`, a rule or presence by `StateName`, a job by `JobName` and a region by `RegionId`.

## The shape of an app

Keep the same parts in the same places in every app, so you can find anything in any of them. The folders follow the rings. Here, for a box office:

```
boxoffice/
  main.kt     picks the technology and the starting data
  App.kt      wires the parts together, and nothing else
  domain/     values, rows, read models, the actor
  store/      tables, the list of tenants, JSON for stored rows
  feature/    domain classes, features and their jobs
  view/       view models and signals
  web/        pages, regions, routes, lenses, the viewer cookie
  fakes/      stand-ins for outside systems
```

- **Dependencies point inward.** `store` and `view` use `domain`, `feature` uses `store`, and `web` uses them all. Nothing in `domain` knows about pages.
- **A page has two halves with one name.** `web/ShowPage.kt` builds the page from its regions, and `view.ShowPageView`, with `ShowPageView.hbs` beside it in resources, is what it renders.
- **Contracts live in `testFixtures`,** beside the driver interfaces they are written against. `test` holds the drivers and the classes that run the contract through each.

It's a convention, not a rule: Fanbelt doesn't look at your folders.

## What a change costs

A publish costs one read for each key that watches it, on each node, and then a render for each viewer whose view differs. Re-rendering a whole region is cheap; what makes an app slow is the shape of its states:

- **A model is bounded by its key.** A window of the newest orders reads its window, not every order: [watch coarse, read narrow](/howto/build_live_ui_with_fanbelt/#watch-coarse-read-narrow).
- **Keep shared and per-viewer apart.** An attribute of a shared row (who reserved a seat) goes in the shared model, and the view picks by viewer. A highlight goes in a small overlay region. Only data that differs per viewer gets a per-viewer key.
- **A state with no key that everyone watches must be cheap.** Don't gather every member's view of the tenant into one: key it per member, so it's read again only when what that member sees changes.
- **Arriving touches only the one arriving.** A stream that writes as it opens or closes publishes to everyone watching what it wrote, and reconnects and deploys multiply it. A visit that marks what the viewer has seen changes only that viewer's own record.
- **Give every filtered field an index, and every list read a limit.**

## Production

- **Schema:** your migrations create every table and an index for each filtered field. The SQL is in [Storage](/ecosystem/aether/reference/fanbelt/storage/#schema).
- **Several nodes:** see [Backplane](/ecosystem/aether/reference/fanbelt/backplane/).
- **Health:** the `Node` reports each request or stream that throws as `RequestFailed` or `StreamFailed`, and answers it with a 500. Add no inner `CatchAll`.

The rest (indexes, poolers, proxies, locking, presence leases) is in [Recipe: production](/howto/run_fanbelt_in_production/#production).

### Settings

`AppInfra` reads these from the `Environment` it's given (pass `ENV` to read them from the process's environment):

| Setting | Default | What it does |
|---|---|---|
| `FANBELT_REDRAW_LIMIT` | 8 | How many live re-reads a node runs at once. Keep it below your connection pool's size. |
| `FANBELT_STREAM_KEEPALIVE` | 2 s | How often each stream is pinged, which keeps it open through proxies and notices a closed tab. |
| `FANBELT_PRESENCE_HEARTBEAT` | 10 s | How often a node renews its presence leases. |
| `FANBELT_PRESENCE_TTL` | 30 s | How long a lease lasts without renewal. Must be more than twice the heartbeat. |
| `FANBELT_BACKPLANE_HEAL` | 5 min | How often every view re-reads, and every recorded job runs, to catch anything a lost message missed. |
| `FANBELT_DEV` | false | Shows the [debug panel](/howto/observe_a_fanbelt_app/#debug-panel) on every page. Leave it off in production. |

## Limitations

- Behind a path-rewriting proxy, `Workspace`'s default lookup needs the prefix added.
- Over HTTP/1.1, a browser stalls after about six open tabs of one app. Serve the app over HTTP/2 to avoid this.
