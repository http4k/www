---
layout: howto
title: "Integrate Fanbelt with other systems"
description: Recipes for webhooks, outside services and background work in Fanbelt apps
tags: [ "Fanbelt" ]
---

### Gradle setup

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
}
```

Until v7, [Fanbelt](/ecosystem/aether/reference/fanbelt/) is only available through the [http4k Enterprise Edition](/enterprise). The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the API.

### Input from another system

Another system changing what people see is an operation with a non-human actor. Here, a CI server reports each build, and a page shows the latest builds. The feature's actor is `Ci`:

{{< kotlin file="builds.kt" region="feature" >}}

Bind the operation with `Statuses()` as its feedback, so it answers with status codes: `202` when accepted, `400` with the errors as text when rejected, and `403` or `404` when a rule refuses:

{{< kotlin file="builds.kt" region="webhook" >}}

The operation returns its `Changes`, and every page showing the builds updates. Mount these routes beside the people's, outside their authentication ([Secure a Fanbelt app](/howto/secure_a_fanbelt_app/#authentication)).

### Reading from another system

A state can show what an outside service says: call its client inside the read. Here, a status page shows what a status service says about the tenant:

{{< kotlin file="status.kt" region="feature" >}}

Build the client over `AppRuntime.http`, so tests answer with a fake service:

{{< kotlin file="status.kt" region="client" >}} A `Region` over `current` is written like any other, and a rule can ask a service the same way, to guard operations and pages ([who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page)).

- **`ctx.tenant` names the tenant to the service.** Code can read its tenant, never choose one.
- **There's no cache.** Every read calls the service, but a region's read is shared by everyone watching it, so calls follow redraws, not viewers. An operation's rule always decides on a fresh answer.
- **A change made in the service publishes nothing.** The region re-reads when a topic it watches is published, or at `ctx.stale(at = …)` (here, a minute on); otherwise it shows the old answer. A `read` inside a `TestTenant` fails a test if a state changes without either.
- **Decide what a failure means.** Here a failed call shows as `Unknown`. A rule should fail closed, and a derived state that throws shows its region's fallback and reports `RedrawFailed`.
- **Gotcha:** the call runs inside the transaction. A region's read holds a read transaction while it waits; an operation's rule holds the write lock, which on Postgres's default locking queues every other write in the tenant. Keep the call fast, and give the client a timeout.

### Showing work in progress

A job's lock keeps other runners away, not other writers. Here, a job charges each order with a payment provider, and a customer can cancel an order while its charge is with the provider. When the domain should know a job has started, the body says so with an operation before it calls out:

{{< kotlin file="progress.kt" region="charge" >}}

`charging` records the fact, and `paid` or `declined` records the provider's answer. `cancel` checks the status first:

{{< kotlin file="progress.kt" region="cancel" >}}

- **`Charging` is a fact,** so pages show it and rules use it: `cancel` refuses a charging order, and `paid` and `declined` accept only a charging one.
- **A run that dies mid-charge isn't stuck.** Its recorded key stays, so it runs again at start-up or the next heal, finds `Charging`, and carries on. The key's lock means no other runner is charging it, so there's no lease or timeout to keep; the provider call must be idempotent, as for any job.
- **Without it,** the operation that records the result decides from current state: `paid` for an order cancelled meanwhile is the domain's to settle, with a refund, say.
