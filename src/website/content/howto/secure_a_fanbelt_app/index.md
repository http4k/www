---
layout: howto
title: "Secure a Fanbelt app"
description: Recipes for authentication and access rules in Fanbelt apps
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

### Authentication

The recipes on this page share one small app: a team's todo lists. Each tenant is one team. A list is open to the whole team, unless its owner makes it private.

Authenticate with http4k (OAuth, OIDC, bearer tokens, your own session cookie), and let `Authenticated` put the principal in a `RequestKey` for the page and its stream alike. Here, `Sessions` looks up who a session cookie belongs to:

{{< kotlin file="routes.kt" region="auth" >}}

Pass `principal` wherever a route or page needs the actor:

{{< kotlin file="routes.kt" region="add" >}}

Mount the people's routes inside the filter, and routes for other systems beside them:

{{< kotlin file="routes.kt" region="mount" >}}

- **Someone it can't identify gets `onRefused`** (a 401 by default), on a page and its stream alike. Past it, pages, views and presence all read the same `principal`, and the view and `onConnect` are given who the page admitted.
- **Where it goes decides what a stranger learns.** Inside `workspace.routes(signedIn(sessions).then(oneTeam))`, an unknown tenant is a 404 for everyone, so someone signed out can tell which tenants exist. If tenant names are private, put it outside, `signedIn(sessions).then(workspace.routes(oneTeam))`, and everyone signed out gets the same refusal.
- **Machines get routes of their own** beside the people's, with no viewer: `workspace.routes(machines)`. [Integrate Fanbelt with other systems](/howto/integrate_fanbelt_with_other_systems/#input-from-another-system) shows one.
- **Membership is the page's rule:** `Viewing(principal, listName, lists.visibleList, …)` refuses both the page and its stream to anyone the rule refuses ([who may see a page](#who-may-see-a-page)). A 404 hides whether the thing exists; answer 403 only where that isn't secret. Here, a private list is hidden from everyone but its owner.
- **Gotcha:** Datastar posts with cookies. Reject cross-site POSTs (an `Origin` that isn't yours) and set cookies `SameSite=Lax`.

### Authorizing from a token's claims

Verify the token in the authentication filter, and let the claims be the actor:

{{< kotlin file="claims.kt" region="claims" >}}

{{< kotlin file="claims.kt" region="rule" >}}

- **Keep the actor small and stable.** It's part of the rule's key: leave out `iat`, `jti` and the raw token.
- **A stream outlives its token.** `ctx.stale(at = actor.expires)` re-reads the rule at expiry, and a page that [names the rule](#who-may-see-a-page) sends the viewer away.

### Who may see a page

An operation names the rule that guards it, and so does a page, in its `Viewing`. Here, a private list is its owner's alone, and only the owner may rename a list:

{{< kotlin file="lists.kt" region="rules" >}}

`add` names `visibleList`, so only someone who may see a list can add to it:

{{< kotlin file="lists.kt" region="add" >}}

The list's page names the same rule:

{{< kotlin file="routes.kt" region="viewing" >}}

| Path | Guarded by | When it asks |
| --- | --- | --- |
| An operation | naming the rule, `operation(visibleList, Added::list)` | every time it runs, in its transaction |
| A page's first paint and stream | naming the rule, `Viewing(principal, listName, visibleList)` | as the request arrives |
| A page that is already open | the same rule, read again | when a topic it watched is published, or at its `ctx.stale` |
| Any other route that reads state | binding the rule as its handler, `workspace.read(lists.listTodos, principal, listName) { todos, _ -> … }` | as the request arrives |

- **One rule, every path.** Adding a todo and seeing the list both read `visibleList`, so who may see and who may act can't drift apart, and the domain tests, which read and execute through `TestTenant`, check it too.
- **An open page is sent away.** The page keeps reading the rule while its stream is open, and moves the viewer on once it stops allowing them. A rule that asks a service outside the app rechecks with `ctx.stale(at = …)`, as a token's expiry does above.
- **Other routes that read state** bind a rule that finds what they show. Here, a CSV download of a list binds `listTodos`, which reads the todos only when `visibleList` allows. The handler gets the todos, and a refused viewer gets 403 or 404:

{{< kotlin file="lists.kt" region="listTodos" >}}

{{< kotlin file="routes.kt" region="csv" >}}

A route that reads nothing, such as a redirect, needs no rule beyond being signed in.

### Where a refused viewer goes

A viewer the rule refuses gets 403 for `Denied` and 404 for `Hidden`, and is sent to `Viewing`'s `leaveTo`, `/` by default. The same script that moves them on arrival is sent to a page they already have open, and that page stops changing. If their own action sends them elsewhere with `GoTo`, they go there instead. A refused stream gets only the status. Where that is is the app's choice. Here, everyone a list is hidden from, and everyone who asks for a list that doesn't exist, goes back to the team's lists, so a private list can't be told from a missing one:

{{< kotlin file="routes.kt" region="viewing" >}}

- **Make the location absolute.** The refused answer has no `<base>`, so a relative one resolves against the page that refused.
