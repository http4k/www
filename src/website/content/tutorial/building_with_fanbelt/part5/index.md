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

- **`AppRuntime`** is everything with side effects: the clock, randomness, the scheduler, events, outbound HTTP and OpenTelemetry. Tests pass a `TestRuntime`.
- **`AppInfra`** is storage, the bus and presence, shared by every feature. Each defaults to in memory.
- **`workspace.routes(…)`** mounts a theatre's pages and routes under `/theatres/{theatre}`.
- **`Node`** is the handler, plus everything with background work. `node.asServer(…).start()` starts them, then serves.

`App` creates no theatres. `main` picks the runtime, the infrastructure and the starting data: here, storage in memory, one theatre created through the app's tenancy, `Theatres`, and a fake payment provider over HTTP:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/main.kt" region="main" >}}

See [wiring](/ecosystem/aether/reference/fanbelt/reference/#wiring-app) and [tenancy](/ecosystem/aether/reference/fanbelt/reference/#tenancy).

### Many nodes

**Swap in a shared bus and presence.** To run several nodes behind any load balancer, `main` gives `AppInfra` a shared transport and presence backend. The features, the pages and `App` don't change. Here, storage is in Postgres, with Redis for the bus and presence:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/features/distributed.kt" region="infra" >}}

Each part comes from its technology's module (`postgres`, `redis`, `exposed`), and only `main` imports them.

**You have:** a runnable app: run `main`, and open `http://localhost:9000/`.

## Step 19. Jobs

**A job is work on one key, done outside any transaction.** Checkout records a `Pending` order, and a job charges the card for that order and records what happened:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/OrdersFeature.kt" region="job" >}}

- **An operation makes work by naming the key:** `charge.topic(order.id)` in checkout's `Changes`. The job runs at once, after commit.
- **The job records what happened through operations, as `System`,** so pages update like any other change.
- **A body that throws runs again a second later,** and recorded work survives a restart.
- **So a charge can happen twice.** Make the outside call idempotent (here the provider is sent the order's id), and read the current state first: the body does nothing unless the order is still `Pending`.

Pass the job to the `Node`: `Node(app, infra, orders.charge)`. In tests, `tenant.runs(orders.charge)` runs it before `execute` returns. Locks, retries and the gotchas are in [jobs](/ecosystem/aether/reference/fanbelt/reference/#jobs).

## Step 20. One test, three depths

**Write the tests as a contract:** an interface of what a fan does and sees, and the scenarios written against it. Each area of the app has its own contract, and the app's contract extends them all:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeDriver.kt" region="fan" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/SeatingContract.kt" region="contract" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/CheckoutContract.kt" region="contract" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeContract.kt" region="contract" >}}

A test class runs everything by implementing one interface and naming its driver:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/BoxOfficeDomainTest.kt" region="test" >}}

**Ann acts, and Bob, already watching, sees.** Checking only through the person who acted proves nothing about everyone else. Each driver runs the same contract at a different depth:

- **The features:** a test tenant (step 10). No HTTP, and fast.
- **The app:** the real `App` in memory, with an emulated Datastar browser, and no server or sleeps.
- **A real browser:** the app served and driven by Playwright, for what only a browser shows, such as morphing and disconnects.

A button the page hides is `Unavailable` in the browser drivers, so the contract asserts `refusedAs(Denied)`. The domain driver proves the exact `Denied`.

**See how a change spreads.** `MarbleEvents`, from `testing`, draws each step of a scenario as one lane:

```
ann reserve @nyc             -✓--------------------------------------
bob reserve @nyc             -----------------------✗----------------
bookings:Midnight Owls @nyc  ---●------------------------------------
#seats(Midnight Owls) @nyc   ---------●------------------------------
#basket(bob) @nyc            -----------------○----------------------
bob #seats @nyc              ---------------------●------------------
```

Read one when a test fails, to see who was sent what and why. See [testing](/ecosystem/aether/reference/fanbelt/reference/#testing) and [marble traces](/howto/observe_a_fanbelt_app/#marble-traces).

## Step 21. Running it for real

Your migrations create the schema, and database storage needs a JSON object that registers every stored value type. The checklist is in [production](/howto/run_fanbelt_in_production/#production). Before you grow the app, read [what a change costs](/ecosystem/aether/reference/fanbelt/reference/#what-a-change-costs) and [the shape of an app](/ecosystem/aether/reference/fanbelt/reference/#the-shape-of-an-app).

## Where to next

- **[The reference](/ecosystem/aether/reference/fanbelt/reference/)** has the API of each concept, the production checklist and the limitations.
- **[The how-to guides](/howto/)** have common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/).
