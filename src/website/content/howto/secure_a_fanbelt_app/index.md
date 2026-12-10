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

[Fanbelt](/ecosystem/aether/reference/fanbelt/) is part of http4k Enterprise Edition. Its `-ee` releases come from [Enterprise Maven](/ecosystem/enterprise/reference/repository/). The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the API.

### Authentication

Authenticate with http4k (OAuth, OIDC, bearer tokens, your own session cookie), and let `Authenticated` put the principal in a `RequestKey` for the page and its stream alike:

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/Viewer.kt" region="auth" >}}

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomPages.kt" region="viewer" >}}

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomPages.kt" region="say" >}}

- **Someone it can't identify gets `onRefused`** (a 401 by default), on a page and its stream alike. Past it, pages, views and presence all read the same `principal`, and the view and `onConnect` are given who the page admitted.
- **Where it goes decides what a stranger learns.** Inside `workspace.routes(identified.then(oneSpace))`, an unknown tenant is a 404 for everyone, so someone signed out can tell which tenants exist. If tenant names are private, put it outside, `identified.then(workspace.routes(oneSpace))`, and everyone signed out gets the same refusal.
- **Machines get routes of their own** beside the people's, with no viewer: `workspace.routes(poly(BuildsWebhook(…))), workspace.routes(identified.then(oneSpace))`.
- **Membership is the page's rule:** `Viewing(viewer, roomName, rooms.visibleRoom, …)` refuses both the page and its stream to anyone the rule refuses ([who may see a page](#who-may-see-a-page)). A 404 hides whether the thing exists; answer 403 only where that isn't secret. Rooms do this for private rooms.
- **Gotcha:** Datastar posts with cookies. Reject cross-site POSTs (an `Origin` that isn't yours) and set cookies `SameSite=Lax`.

### Authorizing from a token's claims

Verify the token in the authentication filter, and let the claims be the actor:

{{< kotlin file="claims.kt" region="claims" >}}

{{< kotlin file="claims.kt" region="rule" >}}

- **Keep the actor small and stable.** It's part of the rule's key: leave out `iat`, `jti` and the raw token.
- **A stream outlives its token.** `ctx.stale(at = actor.expires)` re-reads the rule at expiry, and a page that [names the rule](#who-may-see-a-page) sends the viewer away.

### Who may see a page

An operation names the rule that guards it, and so does a page, in its `Viewing`. In the features example, a private room is its owner's alone, and only the owner may rename a room:

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomsFeature.kt" region="rules" >}}

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomPages.kt" region="viewing" >}}

| Path | Guarded by | When it asks |
| --- | --- | --- |
| An operation | naming the rule, `operation(visibleRoom, Said::room)` | every time it runs, in its transaction |
| A page's first paint and stream | naming the rule, `Viewing(viewer, roomName, visibleRoom)` | as the request arrives |
| A page that is already open | the same rule, read again | when a topic it watched is published, or at its `ctx.stale` |
| Any other route that reads state | binding the rule as its handler, `workspace.read(grid.cells, viewer) { cells -> … }` | as the request arrives |

- **One rule, every path.** Saying something and seeing the room both read `visibleRoom`, so who may see and who may act can't drift apart, and the domain tests, which read and execute through `TestTenant`, check it too.
- **An open page is sent away.** The page keeps reading the rule while its stream is open, and moves the viewer on once it stops allowing them. A rule that asks a service outside the app rechecks with `ctx.stale(at = …)`, as a token's expiry does above.
- **Other routes that read state** bind a rule that finds what they show: the grid's CSV download binds `cells`, so the handler gets the cells and a refused viewer gets 403 or 404. A route that reads nothing, such as a redirect, needs no rule beyond being signed in.

### Where a refused viewer goes

A viewer the rule refuses gets 403 for `Denied` and 404 for `Hidden`, and is sent to `Viewing`'s `leaveTo`, `/` by default. The same script that moves them on arrival is sent to a page they already have open, and that page stops changing. If their own action sends them elsewhere with `GoTo`, they go there instead. A refused stream gets only the status. Where that is is the app's choice. The features example sends everyone a room is hidden from, or who asks for one that doesn't exist, back to the room list, so a private room can't be told from a missing one:

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomPages.kt" region="viewing" >}}

- **Make the location absolute.** The refused answer has no `<base>`, so a relative one resolves against the page that refused.
