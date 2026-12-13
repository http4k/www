---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Testing"
linkTitle: "Testing"
description: "Test a Fanbelt app in memory, in an emulated browser and in a real one."
weight: 10
---

The [tutorial](/tutorial/building_with_fanbelt/part5/) builds one contract and runs it three ways: in memory, in an emulated browser and in a real one. This page covers the API.

## Contracts

Write each scenario once, as a contract, against a driver interface of verbs (`adds`, `watches`, `sees`). Each verb returns a `Verdict`: `Accepted`, `Rejected(reasons)`, `Denied`, `Hidden`, or `Unavailable` when the page offered no way to try. Make one user act, and *another* user, already watching, see the result. The domain driver reads the same states, with the same keys, as the regions show. Wrap checks on other people's screens in `eventually { }`. The test kit is in the `http4k-fanbelt-testing` module.

- **Contracts are interfaces.** A scenario is a `@Test` default method, and the one abstract member is `val driver`. Write one contract for each area of the app, and an app contract that extends them all, so a test class runs everything by implementing one interface and naming its driver.
- **Contracts and driver interfaces go in `testFixtures`.** The drivers, and the tests that implement the contracts, stay in `test`.
- **A missed publish is a missing scenario.** Topics are named by hand in `Changes`, and the contract proves them. Say what everyone else sees after each change, and the tests say which topics an operation forgot.
- **An app's contract runs on one node.** Changes reaching viewers on other nodes, and a node dying with its viewers, are Fanbelt's job, and Fanbelt's own tests prove them. Use `InMemoryCluster` only for something your app adds across nodes.

Here, the box office driver gives each fan three verbs:

{{< kotlin file="contract.kt" region="driver" >}}

The contract makes Ann act and checks what Bob sees:

{{< kotlin file="contract.kt" region="contract" >}}

The domain driver runs the contract on a `TestTenant`, and a test class names it:

{{< kotlin file="contract.kt" region="domainDriver" >}}

## Domain driver: `TestTenant`

`TestTenant` is one tenant, `acme`, on a deterministic `TestRuntime`. It keeps its data in memory, unless its last argument builds storage from its runtime, as `AppInfra`'s does: `TestTenant { runtime -> storage }`. Build features from `tenant.runtime`.

Here, a box office test opens a theatre with one show. Bob watches the show, Ann reserves a seat, and then Bob tries to reserve the same seat. `Theatres` is the app's tenancy, and `BoxOfficeFeature` has a `bookings` state, a `watching` presence, a `watch` visit and a `reserve` operation:

{{< kotlin file="BoxOfficeTest.kt" region="test" >}}


- **The tenant doesn't exist until a step creates it,** and a step before then is `Hidden`, as in the app. Arrange with `given(theatres.open, Actor.System, opening)`, which returns the new `Tenant` and fails the test if refused, or `given(PlainTenancy.create)` for an empty tenant. `create(creation, actor, input)` and `delete(deletion, actor)` return a `Verdict`, to test the app's own creations and deletions. Build the runtime first, then the features and the tenancy from it: `TestTenant(runtime)`.
- **Steps run in the tenant,** with the operation or state as the first argument: `tenant.execute(boxOffice.reserve, actor, seat)` returns a `Verdict`; `read(bookings, show)`, `join(watching, actor, show)` and `carry(looking, actor, key, value)` (no key: `read(state)`, `join(presence, actor)`, `carry(presence, actor, value)`). For several steps, use `with(tenant) { … }`.
- **Arrange with `given(operation, actor, input)`:** it returns the operation's result, and fails the test if it is refused. `tables { … }` reads the tenant's rows no state shows, `tick(duration)` moves the clock and `settle()` runs what's pending.
- The `TestRuntime` you give it records events in `runtime.events`, so a test can check a failure path.
- **Attached to an app:** attach the tenant to the app's infra, so the test acts and reads in the app it drives over HTTP. Build the infra with `val infra = AppInfra(runtime)`, and give it to `App` with `App(runtime) { infra }.apply { start() }`. Then create the tenant through the app's tenancy on that infra, and attach to it with `TestTenant(infra, TenantId.of("acme"))`. The app's runtime needs a `TestScheduler`, which the tenant runs as it settles. The node starts and closes the infra.
- `tenant.runs(orders.charge)` runs those jobs on the tenant's node (here, the payment job from [Jobs](/ecosystem/aether/reference/fanbelt/jobs/)): a named job has run by the time `execute` returns, and its retries run as `tick` moves the clock. Build the features from the tenant first, so they can be given to it.

Here, the payment provider is down for the first charge. The job fails, and it runs again when the clock moves:

{{< kotlin file="../jobs/ChargeTest.kt" region="test" >}}

- **Missed publishes fail the step that missed them.** After each `execute`, `given`, `join`, `carry`, `tick` and `settle`, and before each `read`, every state the test has read is read again, and one that changed without its topics being published fails the step. It only checks states the test has read, so read what a page would show before acting. A visit opens as it would when a page connects (`val visit = tenant.open(boxOffice.watch, bob, show)`). The tenant settles after the visit arrives, and again when it closes.

Here, an operation reserves a seat but publishes nothing:

{{< kotlin file="MissedPublishTest.kt" region="forgets" >}}

The test reads the bookings first, so the step that changes them fails:

{{< kotlin file="MissedPublishTest.kt" region="test" >}}

## UI driver: `asFanbeltWebDriver`

`node.handler.toHttpHandler().asFanbeltWebDriver(scheduler)` is a headless Datastar browser over the real app, on a `TestRuntime(scheduler)`. Make one for each user, with that user's cookie. `verdictAt(errorSelector)` reads the last action's result, and `close()` closes the tab.

{{< kotlin file="ui.kt" region="browser" >}}

The UI driver runs the same contract. It arranges and reads through a tenant attached to the app, and acts through the browsers:

{{< kotlin file="ui.kt" region="attached" >}}

- **Gotcha:** a control the page hides is `Unavailable` in a UI driver, so assert refusals with `refusedAs(Denied)` or `refusedAs(Hidden)`. The domain driver never answers `Unavailable`, so it proves the exact refusal: rules are the security boundary, not the page.

## Real browser: `Http4kBrowser`

`Http4kBrowser(chromium, uri)` comes from `http4k-testing-playwright`. `browser.newPage(cookie)` gives each user a page in its own context. Close the `Playwright` when you're done. `page.verdictAt`, `page.navigates` and `page.posting` mirror the emulator.

The app runs on a real server, so this driver uses `AppRuntime()`, and it arranges and reads through `infra.scope(tenant)`:

{{< kotlin file="playwright.kt" region="playwright" >}}

## Several nodes

`InMemoryCluster` runs several nodes in one test. Build each app with `App(cluster.runtime, cluster.node())`. Its nodes share one storage, in memory unless the last argument builds it from the cluster's runtime (`InMemoryCluster { runtime -> storage }`). `node.dies()` kills one.

{{< kotlin file="ClusterTest.kt" region="cluster" >}}

## Fakes

Pass fakes for external services to `App`, so the UI driver stays deterministic. A `TestRuntime`'s outbound HTTP answers `501 Not Implemented` until you give it one: `TestRuntime(http = fakePaymentProvider)`. The [jobs test](#domain-driver-testtenant) above uses one.

## Marbles

Register `MarbleEvents()` as a JUnit extension, and give it to the runtime with `withEvents`. It draws each test's steps (operations, topics, re-reads, patches), one lane each, as text and HTML in `build/reports/marbles`. Use it to see how a change spread when a test fails or a page redraws more than it should. The HTML groups the lanes by stage (acted, published, redrawn and sent) and draws a line from each step to the steps it led to. A `○` is a read that found nothing new. See [Recipe: marble traces](/howto/observe_a_fanbelt_app/#marble-traces).

{{< kotlin file="ui.kt" region="marbles" >}}
