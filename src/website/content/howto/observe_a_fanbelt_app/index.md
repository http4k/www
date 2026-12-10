---
layout: howto
title: "Observe a Fanbelt app"
description: Recipes for events, tracing, marble diagrams and the debug panel in Fanbelt apps
tags: [ "Fanbelt" ]
---

### Gradle setup

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
    testImplementation("org.http4k:http4k-fanbelt-testing")
}
```

Until v7, [Fanbelt](/ecosystem/aether/reference/fanbelt/) is only available through the [http4k Enterprise Edition](/enterprise). The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the API.

### Stamping events with request context

An edge filter puts the context in a `ThreadLocal`, and an `EventFilter` adds it to every event. Here, the context is the signed-in user, which your authentication filter puts in the `principal` `RequestKey` ([Secure a Fanbelt app](/howto/secure_a_fanbelt_app/#authentication)):

{{< kotlin file="events.kt" region="stamping" >}}

Add `AddActingUser` in `runtime.withEvents(…)`, and put `RememberActingUser` outside `ReportFailures`.

- **Gotcha:** it only reaches events raised on the request's thread. Redraws, background work and the bus don't carry it.

### OpenTelemetry

Every app traces and meters with its runtime's OpenTelemetry. `AppRuntime()` uses `GlobalOpenTelemetry` by default, so an app under the OpenTelemetry Java agent, or one that registers an SDK, needs no wiring. To pass your own, give it to the runtime, and build the infra from that runtime:

{{< kotlin file="telemetry.kt" region="app" >}}

- **Each request** has a server span, and is counted and timed in `http.server.request.count` and `http.server.request.latency`. A page stream is one span, from when the browser connects until the stream closes.
- **Each event** carries the trace that is current when it is raised, and **each outbound call** through `runtime.http` has a client span and sends the trace on.
- **Events go to stdout and to OpenTelemetry** by default, through `FanbeltEvents(openTelemetry)`: onto the current span as a span event, or as a log record when there is no span. To add a sink of your own, pass `events = FanbeltEvents(openTelemetry).and(yours)`.
- **Build the infra from the same runtime,** so the events of operations and storage carry the trace too.
- **Tests:** `TestRuntime` uses `OpenTelemetry.noop()`. To check spans, build an `AppRuntime` with an in-memory SDK and the test's scheduler.
- **Each operation** runs in a span `operation <name>`, inside the request or job that runs it, with `fanbelt.tenant`, `fanbelt.operation` and `fanbelt.outcome`: `changes`, `rejected`, `denied` or `hidden`. Its events are in that span.
- **Each read** runs in a span: `read <state>` for `scope.read`, with `fanbelt.tenant` and `fanbelt.state`, and `read` for a page's first paint or a `reading` block, which reads all its states in one span. A rule's read adds `fanbelt.access`: `allowed`, `rejected`, `denied` or `hidden`.
- **Each presence join and carry** runs in a span `presence join <name>` or `presence carry <name>`, with `fanbelt.tenant` and `fanbelt.presence`. A carry adds `fanbelt.present`, which is `false` when the member wasn't there to carry it.
- **Fanbelt makes its own spans only inside a span:** an operation, read or presence call with no current span runs untraced, so the scheduler's redraws add no traces.
- **Each job** runs in a span `job <name>`, under the operation that named it, on whichever node runs it. Its events, reads, operations and outbound calls are in that span. A job named again before it runs takes the latest operation's trace.
- **Each redraw** is timed in `fanbelt.redraw.duration`, by `fanbelt.region` and by `fanbelt.redraw`: `changed`, `unchanged` or `failed`. The time includes any wait for a redraw slot.
- **Gotcha:** redraws run on the scheduler, so their events carry no trace.

### Marble traces

Every step of a change is an event on `events`: `Executed(operation, actor, key, outcome)` (the key its rule checked, `null` for none), `Published(topic)`, `Redrawn(region, key, changed)` and `Patched(region, actor, sent)`. A marble diagram draws them as one lane each, to show how a change spread: who acted, what was published, what was read again and who was sent what.

- **Record them:** `@RegisterExtension val marbles = MarbleEvents()`, passed as the app's events with `runtime.withEvents(marbles)`. After each test, it draws them as text and HTML in `build/reports/marbles`.
- **Name the lanes:** give the page's `Viewing` the same actor function as the routes, to name lanes by person, and use `marbles.alias(key, name)` to name keys.
- **Narrow it:** `marbles.record { … }` draws only the steps inside it.
- **Pin one down** with an approval test: `approver.assertApproved(AsciiMarbles().render(name, marbles.timeline()).content)`.

This trace comes from a ticket app. Two people, ann and bob, look at the same show, Midnight Owls, in the `nyc` tenant. ann reserves a seat, and then bob tries to reserve the same one:

```
ann reserve @nyc             -✓--------------------------------------
bob reserve @nyc             -----------------------✗----------------
bookings:Midnight Owls @nyc  ---●------------------------------------
#seats(Midnight Owls) @nyc   ---------●------------------------------
#basket(ann) @nyc            -------------●--------------------------
#basket(bob) @nyc            -----------------○----------------------
ann #seats @nyc              -----------●----------------------------
bob #seats @nyc              ---------------------●------------------
```

Read it from left to right. ann's `reserve` changes (`✓`) and publishes the show's bookings. The show's `#seats` region is read again and changes, and ann is sent the new seats. ann's `#basket` is read again and changes. bob's `#basket` is read again, but has nothing new (`○`). bob is sent the new seats. Then bob's `reserve` is rejected (`✗`), so it publishes nothing.

`✓` changes, `✗` rejected, `⊘` denied or hidden, `●` happened, `○` nothing changed.

- **Gotcha:** to move time under a real browser, build the app's `AppRuntime` with a `TestScheduler(Instant.now())` as its `scheduler` and the scheduler's `clock` as its `clock`, start `scheduler.pumping()` so work queued by the server runs without a tick, and move time with `scheduler.tick(by)`. A closed tab is only noticed when a keepalive ping fails, so call `scheduler.noticeClosedTabs()` after closing one.

### Debug panel

To see which parts of a page each push changes, set `FANBELT_DEV=true` in the `Environment` you give `AppInfra`. Then every page the `Node` serves shows a badge in its bottom-right corner.

- **Each push** outlines the elements it changed for a moment, and the badge counts it. Changes made in the browser, such as a `data-show` or typing, don't flash.
- **Click the badge** to turn the panel off or on. The browser remembers your choice.
- **Gotcha:** a page that your app compresses itself gets no panel. The `Node` compresses, so remove your own `Compression` filter.
