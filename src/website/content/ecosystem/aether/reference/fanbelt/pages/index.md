---
category: Reference
type: ecosystem
ecosystem: http4k Aether
title: "Fanbelt: Pages"
linkTitle: "Pages"
description: "Regions, pages and routes: the live web over a feature."
weight: 5
---

A page is drawn from regions, each a live view of one state. Routes run operations, which change what the regions show.

## Regions

A region shows one state: a **key** from the request, the state's value as its **model**, and a **view**.

{{< kotlin file="../code/boxoffice/web/ShowPage.kt" region="seats" >}}

- **Key:** a function of the request, such as a path lens. A state with no key takes none: `Region("todos", renderer, todo.list) { … }`. Key on the viewer only when the *read* differs per viewer; when only the look differs, do it in the view.
- **View:** `{ model, key -> … }`, or `{ model, viewer, key -> … }` when the look differs per viewer; a state with no key drops the key: `{ model -> … }`, `{ model, viewer -> … }`. The viewer is whoever the page's `Viewing` admitted, so a region that uses it only fits a page whose actor is that type. The view reads those and nothing else: no request, no storage, no presence. A look that differs per *page* rather than per viewer, such as which channel in a sidebar is the current one, goes in the browser: the page sets a local signal and the template's `data-class` reads it.
- **Template:** renders exactly one root element carrying the region's id.
- **Absent and failing:** a `null` model renders a "gone" view, which carries the region's id too, so a subject removed while someone watches is just another change. A read or view that throws shows `fallback` and reports `RedrawFailed`, and the rest of the page carries on.
- **Gotcha:** models and view models must be data classes, or unchanged models are re-sent and renders aren't shared.

**Keys and topics.** The key is *which view*; the topic is *what changed*.

- **If the server renders from it, it's in the URL.** Filters, page sizes and paging cursors belong in the key, read from the URL, so changing what you see is following a link, and the new page is live. Only cosmetic state, such as whether a menu is open, stays in the browser.
- **The topic stays coarse,** so operations never need to know which views are open. A filtered view reads the coarse state and filters it; when nothing it shows changed, nothing is sent.
- **A filtered view must read something that changes when its *membership* does.** "My tickets" built from each ticket's own topic misses one newly assigned to you, because it never read it. Read the coarse state, or publish a topic for the set.
- **Share the model; vary the view.** Before you key a region on the viewer, ask whether the browser already knows the difference: the shared seat map marks who reserved each seat, and one CSS rule on each viewer's page colours theirs.

## Pages

{{< kotlin file="../code/boxoffice/web/ShowPage.kt" region="page" >}}

- **`Viewing(actor, key, rule, leaveTo, onConnect)`** is who may view it, and what about. `actor` and `key` are worked out from the request once; `rule` is the rule they must pass, on the key or on the actor alone, and `leaveTo` is where a refused viewer is sent (`/` by default, on arrival or while watching). Leave out what a page doesn't have: the theatre page's `Viewing(asFan, boxOffice.fan)` has no key, and the grid's `Viewing(principal, grid.arrive { it.actor.id })` neither key nor rule.
- **The view and `onConnect` are handed an `Admitted(actor, key, found)`:** the viewer and key the rule checked. It destructures: `{ shell, (_, show, fan) -> … }`. With no rule, `found` is `Unit`; with no key, `key` is.
- **`Layout(regions, renderer, subject, signals) { shell, admitted -> … }`** is what the page draws; one that needs only the shell takes `{ shell -> … }`. What the page shows frozen as it was on arrival, not live, the view reads once from the scope it can be handed, `{ scope, shell, admitted -> … }`: a room's "new since you were last here" is `scope.read(rooms.unseen, Reader(name, me))`, read before entering marks the room seen.
- **`onConnect` runs as their stream opens,** given the tenant's scope and who was admitted, and returns a `Subscription` that's closed when the stream ends.
- **What arriving means is declared on the feature as a `visit`,** and bound as `onConnect`. Its body is given the tenant's scope and returns what leaving closes: `val enter by visit { scope, viewer, name: RoomName -> scope.execute(markSeen, viewer, name); val lease = scope.join(here, viewer, name); Subscription { scope.execute(markSeen, viewer, name); lease.close() } }`, and a visit whose actor and input are the page's actor and key is an `onConnect` as it stands: `Viewing(viewer, roomName, rooms.visibleRoom, leaveTo, rooms.enter)`. One that isn't maps who was admitted: `grid.arrive { it.actor.id }`, for one with no input. A test opens it in the tenant: `tenant.open(rooms.enter, ann, plans)`.
- **A visit can be guarded by a rule,** with the same forms as an operation, and is then handed what the rule found: `val watch by visit(fan) { scope, _, show: ShowId, fan -> scope.join(watching, fan.id, show) }` needs no `when` on box office's sealed `Actor`, because the `fan` rule narrowed it. A refusal opens nothing, and Denied or Hidden is reported as `VisitRefused`, with the visit, the actor, the key and the rule, so a test that opens it for someone the page would refuse is refused too.
- **A visit is a domain fact, not a page's load script.** `rooms.enter` means "in this room, and all of it seen" whichever page binds it. A page can still join one presence inline in `onConnect`, but a visit can be opened in a test and guarded by the same rule as the page, so prefer one.
- **With no rule,** a page is open to the tenant, and `Page(workspace, layout)` has no viewer at all.
- **A key that doesn't parse is a 400,** for the page and its stream, as a region's is.
- **The viewer is worked out for the first paint and the stream alike,** so the view and `onConnect` are given the same one.
- **Mount it** with `"/shows/{show}" bind ShowPage(…)`: the first paint and one stream for every region, on one route.

```html
<base href="{{shell.base}}">
<body data-init="{{shell.connect}}" data-signals="{{shell.signals}}">
{{{shell.regions.seats}}}
```

- **`shell.signals`** comes from the page's signals class: each field with its default, plus an `errors` entry for each.
- **`subject`** names the region the page is about. If its state is absent on first paint, the page renders the absent view and answers 404.
- **URLs are relative to the tenant root** (`shows/{{show}}/checkout`).
- **Reading a page never writes.** If arriving should change something, declare it as a `visit` and bind it as `onConnect`.
- **Gotcha:** open the stream with `{{shell.connect}}`, never a hand-written `@get`, or the page goes dead after a deploy.

### One-shot reads

Something that needn't stay live, such as a download, is a route that binds a rule and reads once:

{{< kotlin file="../code/features/grid/GridFeature.kt" region="cells" >}}

{{< kotlin file="../code/features/grid/GridRoutes.kt" region="csv" >}}

The rule finds what may be served, `Hidden` when it's missing. Later changes don't show until it's fetched again. A panel or modal binds the same way, answering with `datastarElements` into an empty placeholder outside the page's regions.

## Routes

Invoke an operation with the workspace, the actor and where its input comes from:

{{< kotlin file="../code/boxoffice/web/BoxOfficeRoutes.kt" region="routes" >}}

{{< kotlin file="../code/features/rooms/RoomPages.kt" region="say" >}}

- **With signals,** the input function gets the parsed signals class, and the key when the binding names one (`roomName`, worked out from the request as `Viewing`'s key is); it never gets the request. **Without signals,** the input is worked out from the request alone: a lens (`input = showId`) or a function (`{ ShowSeat(showId(it), seat(it)) }`).
- **A feature with no actors** (`Feature<Domain, Unit>`) binds without one: `workspace.execute(todo.toggle, input = todoId)`.

| Outcome | Answer |
|---|---|
| `Changes` | Resets the `reset` signals and clears the page's errors. The result goes to the `Feedback`. |
| `Rejected` | Sets the `errors` signal for each rejected field and clears the page's other errors, to this viewer only. |
| `Denied` | 403 |
| `Hidden` | 404 |

The default `Feedback` is `ErrorSignals`; `GoTo` moves the browser. A route never publishes and never returns HTML. A hand-written route that reads a lens wraps itself in `CatchLensFailure()`.

Mount the tenant's routes and pages with `workspace.routes(…)` beside the app's own:

{{< kotlin file="../code/boxoffice/App.kt" region="mount" >}}
