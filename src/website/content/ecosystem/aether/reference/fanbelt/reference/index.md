---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Overview"
linkTitle: "Overview"
weight: 1
description: "Fanbelt's concepts, and the shape of its API."
---

This section covers Fanbelt's concepts and the few rules that shape every call. Each concept has its own page: what to call, with what, and the gotcha that bites. The [tutorial](/tutorial/building_with_fanbelt/part1/) teaches the concepts in order, and the [how-to guides](/howto/) show common patterns. The snippets come from the tutorial's **box office**: each theatre is a tenant, fans watch a show's seat map, and they reserve seats. Each page shows the parts of it that it uses.

```mermaid
sequenceDiagram
    participant B as Browser
    participant O as Operation
    participant Bus
    participant R as Region
    B->>O: an action POSTs: workspace.execute(operation)
    O->>O: domain writes, returns Changes.of(states)
    O->>Bus: commit, then publish "topic changed"
    Note over Bus: on every node
    Bus->>R: re-render
    R-->>B: SSE patch
```

## Concepts

| You write | What it is | Library type |
|---|---|---|
| [Values](/ecosystem/aether/reference/fanbelt/data/#values-and-rows) | A value type for every domain string or id | values4k `StringValue`/`UUIDValue` |
| [Rows](/ecosystem/aether/reference/fanbelt/data/#values-and-rows) | Data classes stored as JSON documents, keyed by `id` | `Identified<ID>` |
| [Tables object](/ecosystem/aether/reference/fanbelt/data/#tables) | Typed handles to the app's tables | `Tables`, `Table<ID, T>`, `TableName` |
| [Domain class](/ecosystem/aether/reference/fanbelt/data/#the-domain-class) | The app's logic over its stored data, built per transaction | — |
| [Feature](/ecosystem/aether/reference/fanbelt/features/) | **States** (named, keyed reads), **rules**, **operations**, **visits** and [**jobs**](/ecosystem/aether/reference/fanbelt/jobs/) | `Feature`, `State`, `Operation`, `Visit`, `Job` |
| [Regions](/ecosystem/aether/reference/fanbelt/pages/#regions) | Live parts of a page: an id, a key, a state and a view | `Region` |
| [Pages](/ecosystem/aether/reference/fanbelt/pages/#pages) | A route serving HTML plus one SSE stream for its regions | `Page` |
| [Routes](/ecosystem/aether/reference/fanbelt/pages/#routes) | POST routes binding signals or the request to an operation | `workspace.execute(operation, actor, input)` |
| [Tenancy](/ecosystem/aether/reference/fanbelt/tenancy/) | How tenants are created, deleted and listed | `Tenancy`, `PlainTenancy`, `workspace.directory` |
| [`App`](/ecosystem/aether/reference/fanbelt/running/) | The function that wires everything and returns a `Node` | `AppRuntime`, `AppInfra`, `Node` |

## Where code runs

All code runs in one tenant. These are the handles it gets:

- **Tenant:** one of your product's separate spaces, such as a theatre. Its rows, topics and presence are its own, and code in it can't reach another. See [Tenancy](/ecosystem/aether/reference/fanbelt/tenancy/).
- **Infra:** what every node shares: storage, the transport and presence. `main` builds it once, as `AppInfra`. See [Running an app](/ecosystem/aether/reference/fanbelt/running/).
- **Workspace:** the app's HTTP side, `Workspace(infra, "/theatres/{theatre}")`. It finds each request's tenant, and binds routes to operations, rules and presence. See [Finding the tenant in a request](/ecosystem/aether/reference/fanbelt/tenancy/#finding-the-tenant-in-a-request).
- **Scope:** one tenant, for code with no request, such as a job's body, a visit's body or a page's `onConnect`. Fanbelt hands it to that code. See [Scopes and membership](/ecosystem/aether/reference/fanbelt/tenancy/#scopes-and-membership).
- **`ctx`:** the read-only context of a derived state or a rule.

## The shape of the API

Every call follows the same few rules, so you can guess a call you haven't seen.

- **Things are declared or constructed.** A feature declares its states, rules, operations, presences, visits and jobs (`val reserve by operation(fan) { … }`), and each one takes its name from its property. The web's parts are constructed: `Region(…)`, `Layout(…)`, `Viewing(…)`, `Page(workspace, layout, viewing)`, `Workspace(…)`.
- **Actions are `context.verb(thing, …)`.** The context says where it runs, and the thing is the first argument:

| Context | Where | Verbs |
|---|---|---|
| `ctx` | a derived state's or rule's block | `read` |
| `scope` | a job, a visit, `onConnect` | `read`, `execute`, `join`, `carry`, `open` |
| `workspace` | a route, for a person or a machine such as a webhook: returns an `HttpHandler` | `read` (a rule), `execute` (an operation), `carry` (a presence) |
| `workspace` | inside a route that creates or lists tenants | `create`, `delete` (a tenancy's creation or deletion), `directory` (across every tenant) |
| `tenant` | a test | `read`, `execute`, `given`, `join`, `carry`, `open` |

- **The actor comes before the key,** in calls, declarations and lambdas alike: `scope.join(watching, fan, show)`, `presence(Members, Keys)`, `rule { ctx, actor, key -> }`, a region's view `{ model, actor, key -> }`.
- **If one form of a call exists, every form does:** with and without a key, and with and without an actor. Leave out what you don't have: `scope.read(shows)`, `workspace.read(boxOffice.fan, asFan) { fan -> }`.
- **Lambdas get values, never the request.** A binding works out the actor and key from the request and passes them in.
