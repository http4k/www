---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Jobs"
linkTitle: "Jobs"
description: "Work that runs after an operation commits, on one node per key."
weight: 4
---

Here, a box office charges each order with a payment provider. `checkout` places an order and names the `charge` job for it. The job asks the provider, then records the answer with `paid` or `declined`:

{{< kotlin file="orders.kt" region="job" >}}

A job is work on one key, a value type whose factory it is given. Its body gets the tenant's `scope` and the key, with no transaction open, reads what it needs (here the order), and records what it did by executing operations.

- **Named by an operation:** `Changes.of(charge.topic(placed.id))`, with as many keys as you like. That records a row for the job and key in the tenant's `fanbelt_jobs` table, in the operation's own transaction, and after commit wakes every node running `Jobs`, which runs it at once. If the wake is lost, the work is late, never lost.
- **Done when the body returns:** the row is deleted.
- **A body that throws** is one `JobFailed(job, key, cause)` event, naming the key that failed. The row stays, and the key runs again a second later, or at once after a restart.
- **No backoff or giving up in Fanbelt.** An app that wants to give up records its attempts in its own domain, and the body does nothing once it has given up.
- **Recorded work is found again:** at start-up, when the bus reconnects, and once per heal (`FANBELT_BACKPLANE_HEAL`, five minutes by default), `Jobs` reads every recorded row and runs it.
- **One node per key:** each run takes a lock on its job, tenant and key, without waiting. A node that can't take it leaves the key to the holder, which runs it again if it was named during the run. A key named just as the run finishes waits for the next heal.
- **The lock keeps runners apart, and nothing else.** Operations never take it, so the key's state can change while the body runs, and the operation that records the result decides from the state as it is then. To make "in progress" something others can see, see [showing work in progress](/howto/integrate_fanbelt_with_other_systems/#showing-work-in-progress).
- **Locks come from the storage.** SQL storage takes the database's session locks (advisory locks on Postgres, `GET_LOCK` on MySQL), which hold across nodes and go with a dead node's connection. If a live node's lock connection fails, its running jobs carry on while another node may start the same keys, so a key can run twice at once. In-memory storage locks within the process.
- **Run them:** pass them to the `Node`: `Node(app, infra, orders.charge)`. A node runs only the jobs it's given, so a worker process can run them over the same storage and transport while the web nodes leave them out.

**Gotchas:**

- **At least once.** A node can make the outside call and die before the row is deleted, and the key runs again. Make outside calls idempotent, with a key the far end checks.
- **A body can run when its work is already done,** so it reads current state first, as `charge` checks the order is still `Pending`.
- **The key is a value type, and the job is given its factory** (`job(OrderId)`), which writes the key as text and turns the recorded text back into a key.
- **SQL storage needs the `fanbelt_jobs` table.** Create it in your migrations: the SQL is in [Schema](/ecosystem/aether/reference/fanbelt/storage/#schema). If a large backlog is likely on Postgres, index it: `CREATE INDEX ON fanbelt_jobs (seq)`.
- **A body waiting on a slow call keeps its key locked** until it returns. Set a timeout on the client.
- **A job's name is its property name,** unless given one: `job(OrderId, name = JobName.of("charge")) { … }`. `Jobs` refuses two jobs with the same name.
- **Recorded rows hold the job's name and key as text.** So renaming a job's property, or narrowing its key's type, strands the rows waiting at deploy. To rename the property safely, keep the old name with `name =`.
