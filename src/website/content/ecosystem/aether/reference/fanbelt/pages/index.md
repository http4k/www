---
category: Reference
type: ecosystem
early_access: true
ecosystem: http4k Aether
title: "Fanbelt: Pages"
linkTitle: "Pages"
description: "Regions, pages and routes: the live web over a feature."
weight: 4
---

A page is drawn from regions, each a live view of one state. Routes run operations, which change what the regions show. The examples come from the box office, where fans reserve seats at shows. `BoxOfficeFeature` has a `seatMap` state for each show, a `fan` rule that admits only fans, and operations to reserve and release seats.

## Regions

A region shows one state: a **key** from the request, the state's value as its **model**, and a **view**.

The key comes from the request, here with a path lens:

{{< kotlin file="web.kt" region="lenses" >}}

{{< kotlin file="web.kt" region="seats" >}}

- **Key:** a function of the request, such as a path lens. A state with no key takes none: `Region("shows", renderer, boxOffice.shows) { … }`. Key on the viewer only when the *read* differs per viewer; when only the look differs, do it in the view.
- **View:** `{ model, key -> … }`, or `{ model, viewer, key -> … }` when the look differs per viewer; a state with no key drops the key: `{ model -> … }`, `{ model, viewer -> … }`. The viewer is whoever the page's [`Viewing`](#pages) admitted, so a region that uses it only fits a page whose actor is that type. The view reads those and nothing else: no request, no storage, no presence.
- **Template:** the region's `renderer`, an http4k `TemplateRenderer`, renders what the view returns. The template renders exactly one root element carrying the region's id.
- **Absent and failing:** a `null` model renders a "gone" view, which carries the region's id too, so a subject removed while someone watches is just another change. A read or view that throws shows `fallback` and reports `RedrawFailed`, and the rest of the page carries on.
- **Gotcha:** models and view models must be data classes, or unchanged models are re-sent and renders aren't shared.

**Keys and topics.** The key is *which view*; the topic is *what changed*.

- **If the server renders from it, it's in the URL.** Filters, page sizes and paging cursors belong in the key, read from the URL, so changing what you see is following a link, and the new page is live. Only cosmetic state, such as whether a menu is open, stays in the browser.
- **The topic stays coarse,** so operations never need to know which views are open. A filtered view reads the coarse state and filters it; when nothing it shows changed, nothing is sent.
- **A filtered view must read something that changes when its *membership* does.** "My tickets" built from each ticket's own topic misses one newly assigned to you, because it never read it. Read the coarse state, or publish a topic for the set.
- **Share the model; vary the view.** Before you key a region on the viewer, ask whether the browser already knows the difference: the shared seat map marks who reserved each seat, and one CSS rule on each viewer's page colours theirs.

## Pages

The show's page draws the seat map for fans, and counts each fan as watching while their page is open. `asFan` works the actor out from the signed-in fan, which an http4k filter puts in the request:

{{< kotlin file="web.kt" region="viewer" >}}

{{< kotlin file="web.kt" region="page" >}}

- **`Viewing(actor, key, rule, leaveTo, onConnect)`** is who may view it, and what about. `actor` and `key` are worked out from the request once; `rule` is the rule they must pass, on the key or on the actor alone, and `leaveTo` is where a refused viewer is sent (`/` by default, on arrival or while watching). Leave out what a page doesn't have: a page that lists every show, `Viewing(asFan, boxOffice.fan)`, has no key, and `Viewing(principal)` has neither key nor rule.
- **The view and `onConnect` are handed an `Admitted(actor, key, found)`:** the viewer and key the rule checked. It destructures: `{ shell, (_, show, fan) -> … }`. With no rule, `found` is `Unit`; with no key, `key` is.
- **`Layout(regions, renderer, subject, signals) { shell, admitted -> … }`** is what the page draws. `signals` is the page's [signals](#signals) class. A layout that needs only the shell takes `{ shell -> … }`. To show something as it was on arrival, not live, the view takes the scope and reads it once: `{ scope, shell, admitted -> … }`. For example, read "new since you were last here" before the visit marks everything as seen.
- **`onConnect` runs as their stream opens,** given the tenant's scope and who was admitted, and returns a `Subscription` that's closed when the stream ends.
- **What arriving means is the feature's [visit](/ecosystem/aether/reference/fanbelt/features/#visits),** bound as `onConnect`. If a visit's actor and input match the page's actor and key, bind it as it is, as `onConnect = boxOffice.watch` does above. If they don't, map who was admitted to the visit's actor, as `arrive { admitted -> admitted.actor.id }` does for a visit with no input. A page can still join one presence inline in `onConnect`, but a visit can be opened in a test and guarded by the same rule as the page, so prefer a visit.
- **A refused viewer is reported** as `PageRefused`, with the rule, the actor and the key.
- **With no rule,** a page is open to the tenant, and `Page(workspace, layout)` has no viewer at all.
- **A key that doesn't parse is a 400,** for the page and its stream, as a region's is.
- **The viewer is worked out for the first paint and the stream alike,** so the view and `onConnect` are given the same one.
- **Mount it** with `"/shows/{show}" bind ShowPage(…)`: the first paint and one stream for every region, on one route.

```html
<base href="{{shell.base}}">
<body data-init="{{shell.connect}}" data-signals="{{shell.signals}}">
{{{shell.regions.seats}}}
```

- **`shell.signals`** comes from the page's [signals](#signals) class: each field with its default, plus an `errors` entry for each.
- **`subject`** names the region the page is about. If its state is absent on first paint, the page renders the absent view and answers 404.
- **URLs are relative to the tenant root** (`shows/{{show}}/checkout`).
- **Reading a page never writes.** If arriving should change something, declare it as a `visit` and bind it as `onConnect`.
- **Gotcha:** open the stream with `{{shell.connect}}`, never a hand-written `@get`, or the page goes dead after a deploy.

### One-shot reads

Something that needn't stay live, such as a download, is a route that binds a rule and reads once:

{{< kotlin file="boxoffice.kt" region="seatingPlan" >}}

{{< kotlin file="web.kt" region="csv" >}}

- **The route binds a rule as its handler,** and works out the actor and key from the request as a page does: `workspace.read(boxOffice.seatingPlan, asFan, showId) { map, _ -> … }`, or `workspace.read(boxOffice.fan, asFan) { fan -> … }` for a rule with no key. A refusal answers 403 (404 for `Hidden`), and a key that doesn't parse answers 400. A refusal is reported as `ReadRefused`, with the rule, the actor and the key. See [Recipe: who may see a page](/howto/secure_a_fanbelt_app/#who-may-see-a-page).
- **The handler gets what the rule found,** then the actor and the key if it names them, in the same order as a region's view: `{ found -> }`, `{ found, actor -> }` for a rule with no key, `{ found, key -> }` and `{ found, actor, key -> }`. It never gets the request, so anything else it needs belongs in the rule's key.

The rule finds what may be served, or answers `Hidden` when it's missing. Later changes don't show until it's fetched again. A panel or modal binds the same way, answering with `datastarElements` into an empty placeholder outside the page's regions.

## Signals

Signals are the browser's small pieces of state, such as a field's text or an error. A page declares them once, as its signals class, with a default for each field: here, `data class ShowSignals(val seat: String = "")`.

- **A route that takes signals** gets them parsed into the class, and `reset` names the ones to clear when the operation succeeds. See [Routes](#routes).
- **Gotcha:** keep typed text in a `String` signal, and check it in the operation ([Checking input](/ecosystem/aether/reference/fanbelt/features/#operations)). A typed signal that doesn't parse is a 400, not a field error.
- **Per-page looks go in the browser.** If a look differs per *page* rather than per viewer, such as which sidebar channel is the current one, the page sets a local signal and the template's `data-class` reads it.

## Routes

Invoke an operation with the workspace, the actor and where its input comes from:

{{< kotlin file="web.kt" region="routes" >}}

- **With signals,** the input function gets the parsed signals class, and the key when the binding names one (`showId`, worked out from the request as `Viewing`'s key is); it never gets the request. **Without signals,** the input is worked out from the request alone: a lens (`input = showId`) or a function (`{ Pick(showId(it), seat(it)) }`).
- **A feature with no actors** (`Feature<Domain, Unit>`) binds without one: `workspace.execute(todo.toggle, input = todoId)`.

| Outcome | Answer |
|---|---|
| `Changes` | Resets the `reset` signals and clears the page's errors. The result goes to the `Feedback`. |
| `Rejected` | Sets the `errors` signal for each rejected field and clears the page's other errors, to this viewer only. |
| `Denied` | 403 |
| `Hidden` | 404 |

The default `Feedback` is `ErrorSignals`; `GoTo` moves the browser. A route never publishes and never returns HTML. Wrap a hand-written route that reads a lens in `CatchLensFailure()`.

Mount the tenant's routes and pages with `workspace.routes(…)` beside the app's own:

{{< kotlin file="web.kt" region="mount" >}}
