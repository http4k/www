---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Tenancy"
linkTitle: "Tenancy"
description: "Create, delete and list tenants, and keep each request in one."
weight: 5
---

A tenant is one of your product's separate spaces, such as a theatre. Every request belongs to one tenant, and your code can't reach into another.

## Creating and deleting tenants

Here, each theatre in a box office is a tenant. A new theatre opens with its first shows, written by a domain class of the tenancy's own:

{{< kotlin file="tenancy.kt" region="domain" >}}

`Theatres` opens a theatre with an `Opening`, and only the system may close one:

{{< kotlin file="tenancy.kt" region="tenancy" >}}

{{< kotlin file="tenancy.kt" region="usage" >}}

- **A tenant exists while its `Tenant` row does.** Fanbelt keeps the row, with the tenant's id and when it was created, in the `fanbelt_tenants` table. Everything else the tenant stores belongs to that row: in SQL, each document table and `fanbelt_jobs` refer to it (see [Schema](/ecosystem/aether/reference/fanbelt/storage/#schema)).
- **What the app keeps about a tenant goes in the app's own tables,** such as a theatre's name. Its operations change it, and its states read it, so open pages show each change.
- **A tenancy is declared as a feature is,** over the feature's domain, or over a domain of its own: `Tenancy<Domain, Actor>({ tables -> … })`. It holds no [infra](/ecosystem/aether/reference/fanbelt/reference/#where-code-runs). Its creations and deletions take rules as operations do: `creating(rule) { domain, actor, input, found -> … }` and `deleting(rule) { domain, actor, found -> … }`.
- **`by creating { domain, actor, input -> … }` creates the tenant, then runs the block in it, as the actor,** to write the tenant's first rows. The block answers as an operation does, so it can name topics and jobs, which run in the new tenant. `theatres.open(infra, tenant, actor, input)` gives the new `Tenant`. If the block or its rule refuses, the tenant isn't created. A tenant that exists already is `Rejected` on the field `tenant`.
- **`by deleting { domain, actor -> … }` runs the block in the tenant, as the actor,** and answers `Allowed(Unit)` or refuses. If it allows, Fanbelt deletes the tenant's row in the same transaction, and with it every row and recorded job the tenant has. The block names no topics or jobs. `theatres.close(infra, tenant, actor)` gives `Unit`. A tenant that doesn't exist is `Rejected` on the field `tenant`. Presence expires on its own.
- **`PlainTenancy` creates and deletes whenever asked:** `PlainTenancy.create(infra, id)` and `PlainTenancy.delete(infra, id)`.
- **A route creates and deletes through the workspace,** which runs them on its infra: `workspace.create(theatres.open, id, actor, input)` and `workspace.delete(theatres.close, id, actor)`, with the same forms for no actor or input. `main` holds the infra, so it calls the tenancy directly.
- **`workspace.directory { tenants -> … }`** pages through the tenants that exist, across every tenant: `workspace.directory { it.page(after = after, limit = 20) }` gives them oldest first. See [Listing tenants](#listing-tenants) for the app's own facts.

## Finding the tenant in a request

- **The tenant is the template's one path variable.** For subdomain or token tenancy, pass both functions: `Workspace(infra, template, tenant = { request -> … }, root = { tenant -> Uri })`.
- **`workspace.routes(…)` answers 404** for a tenant that doesn't exist, for pages, routes and streams alike. It reads the tenant's row on every request.
- **An operation that writes in a tenant that doesn't exist is `Hidden`,** and writes nothing. That is what a request gets when a delete wins the race with it.
- **A delete sends the viewers of the tenant's open pages away,** to where the page's `Viewing` sends a refused viewer (`/` unless it names `leaveTo`), and ends their streams.

## Scopes and membership

- **A scope is only ever handed to you,** never fetched. A job's body and a visit's body each get one, and so do a `Viewing`'s `onConnect` and a `Layout`'s view, which uses it to read what it shows as it was on arrival. Routes bind operations, rules and presence instead. `workspace.uri(request)` is the tenant's root.
- **`App` creates no tenants;** `main` creates the ones it starts with ([tutorial part 4](/tutorial/building_with_fanbelt/part4/#step-4-routes-and-theatres)).
- **Membership ("not yours") is a rule:** a page names it in its `Viewing`, and a route that reads state binds it. See [Recipe: who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page).

## Listing tenants

What the app keeps about a tenant, such as its name, goes in a table of its own, with the tenant as each row's id. Operations in each tenant write its row, and `workspace.directory` reads the rows of every tenant:

{{< kotlin file="directory.kt" region="theatre" >}}

{{< kotlin file="directory.kt" region="usage" >}}

- **`workspace.directory(name, type) { directory -> … }` reads a table keyed by `TenantId`,** so each tenant has at most one row in it.
- **A directory only pages,** with the same `where`, order and cursor as a table. A change goes through an operation in its tenant, so open pages show it.
- **A tenant with no row isn't listed.** `workspace.directory { … }` lists every tenant.
