---
title: "Live Apps with Fanbelt Part 4: The web"
description: Routes, regions and pages that stay live in every browser
weight: 4
series: Live Apps with Fanbelt
---

Out of process: two new things, the browser and HTTP.

## Step 11. Just enough http4k and Datastar

**http4k is the server side.** A server is a function from `Request` to `Response` (an `HttpHandler`), and `routes` composes them:

{{< kotlin file="http.kt" region="routes" >}}

Everything Fanbelt gives you to mount is one of those functions. A `Filter` wraps a handler (`filter.then(handler)`). A **lens** reads a typed value from a request: `Path.value(ShowId).of("show")` is a `(Request) -> ShowId`, and answers 400 if it doesn't parse. A `PolyHandler` (`poly(…)`) serves HTTP and server-sent events (SSE) together. Templates come from any http4k template module, given a `ViewModel` data class. The box office uses Handlebars, from `http4k-template-handlebars`.

**[Datastar](https://data-star.dev) is the browser side:** a small script that gives HTML attributes behaviour. An attribute posts to the server, and the response is HTML to swap in, or a signal.

**Signals** are the browser's small piece of state: the text in a field, an error message. In attributes, `$errors.seat` reads one and `$title = 'x'` writes one. In Fanbelt you never declare them yourself; the page renders them from a Kotlin class (step 14).

| Attribute | Meaning |
|---|---|
| `data-on:click="…"`, `data-on:submit`, `data-on:change` | Runs the expression on that event. `evt` is the event. |
| `data-bind:title` | Two-way binds an input's value to `$title`. |
| `data-show="$errors.seat"` | Shows the element only while the expression is truthy. |
| `data-text="$errors.seat"` | Sets the element's text. |
| `data-init="…"` | Runs the expression when the element appears. |

**Actions** talk to the server: `@post('…')` sends every signal as JSON, and `@get(url)` makes a GET. A response patches **signals**, or **elements**: HTML that Datastar matches to the page *by id* and morphs in, changing only what differs. An action whose response is an event stream keeps it open and applies each patch as it arrives. That's how a page stays live.

That's all of either that this tutorial needs.

## Step 12. Routes

**An operation is bound to a POST route by invoking it** with the workspace, the actor and where its input comes from:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/BoxOfficeRoutes.kt" region="routes" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/lenses.kt" region="lenses" >}}

```html
<button id="seat-{{seat}}" class="seat" data-on:click="@post('shows/{{../../show}}/seats/{{seat}}/reserve')">{{number}}</button>
```

- **The workspace finds the tenant** from the URL, and the operation runs in that tenant. `theatres` says which theatres there are ([step 18](/tutorial/building_with_fanbelt/part5/#step-18-the-app)).
- **The actor is a function of the request.** The request says who the *user* is (here, an anonymous cookie the app sets on its home page); this function says which *actor* they act as. A real app authenticates with http4k: see [Recipe: authentication](/howto/secure_a_fanbelt_app/#authentication).
- **The input is any `(Request) -> Input`:** path lenses here, so "12F" is a 400 before the operation runs. It can also come from the signals Datastar posts, as the [todo example](https://github.com/http4k/fanbelt-examples/tree/master/todo)'s routes do.

What the route answers:

| Outcome | Answer |
|---|---|
| Changes | A signals patch clearing any error the page was showing. |
| Rejected | A signals patch setting `errors.seat`, to this viewer only. The page shows it: `<p class="error" data-show="$errors.seat" data-text="$errors.seat"></p>`. |
| Denied | 403, and nothing is shown. |
| Hidden | 404, and nothing is shown. |

The route never answers with new UI and never publishes. The page changes because regions re-render, for everyone at once, the person who clicked included. The operation is the behaviour, and step 10 ran it with no route at all.

**A route that only reads binds a rule the same way,** for something that isn't live, such as the features example's CSV download. It's handed what the rule found and the key, and a refusal answers 403 or 404.

**You have:** a way for the browser to act.

## Step 13. Regions

**A region is a live part of a page, showing one state.**

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/view/views.kt" region="showsView" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/TheatrePage.kt" region="shows" >}}

```html
<div id="shows">
  <ul>{{#each shows}}<li><a href="shows/{{id}}">{{title}}</a></li>{{/each}}</ul>
</div>
```

- **Model: read once.** The state's value, shared by everyone watching. If it's equal to the last one, nothing is sent, which is why models are data classes.
- **View: per viewer.** `(model, key) -> ViewModel`, or `(model, viewer, key)` when the look differs per viewer, where the viewer is whoever the page admitted. It reads those and nothing else, not even the request. A state with no key drops the key: `(model)` or `(model, viewer)`.
- **Template: the view as HTML.** http4k finds it by the view model's name, so `ShowsView` renders `ShowsView.hbs`. Its root element carries the region's id; that's how Datastar knows where to morph the next version in.

### Keys: which view

The seat map is one per show, so its region takes the key from the request:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="seats" >}}

- **The key is *which view*; the topic is *what changed*.** `showId` is the lens the routes use. Everyone watching one show shares one model, and a reservation on one show redraws that show's seat map and no other.
- **If the server renders from it, it's in the URL.** Changing what you see is following a link, and the new page is live. Filters, page sizes and paging cursors belong in the key, read from the URL; only cosmetic state, such as whether a menu is open, stays in the browser.
- **The topic stays coarse,** so operations never need to know which views are open. A filtered view reads the coarse state and filters it; when nothing it shows changed, nothing is sent.
- **A filtered view must read something that changes when its *membership* does.** "My tickets" built from each ticket's own topic misses one newly assigned to you, because it never read it. Read the coarse state, or publish a topic for the set.

### Absence is a value

- **A missing show is a `null` model,** and the view renders a "gone" view that carries the region's id too. A show removed while someone watches is just another change.
- **Arriving at a missing one is a 404,** when the region is the page's `subject` (step 15).
- **A read or render that throws** shows the region's `fallback` and reports `RedrawFailed`. The rest of the page carries on.

A region is re-read on every change it watches, so read only what's on screen: see [Recipe: growing lists](/howto/build_live_ui_with_fanbelt/#growing-lists).

**You have:** one state, rendered, for each thing it's about.

## Step 14. Pages

**A page is one route for the first render and the stream.**

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/view/views.kt" region="theatrePageView" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/TheatrePage.kt" region="theatrePage" >}}

- **A `Layout` is what the page draws:** its regions, how to render them, and a view of the whole page, built from the `PageShell`.
- **A `Viewing` is who may view it:** how to get the actor from the request, and the rule they must pass. A viewer it refuses gets 403, or 404 if `Hidden`. They're sent to `/` on arrival, or as soon as the rule stops allowing them.
- **The browser loads the page, then asks the same URL for a stream:** every region, live, over one connection. (http4k picks between the two by the request's `Accept` header.)

The page template is given the `PageShell`:

```html
<head>
  <base href="{{shell.base}}">
  <script type="module" src="https://cdn.jsdelivr.net/gh/starfederation/datastar@v1.0.4/bundles/datastar.js"></script>
</head>
<body data-init="{{shell.connect}}">
  <h1>What's on</h1>
  {{{shell.regions.shows}}}
</body>
```

- **`shell.regions.shows`** is the region's first render; the triple braces stop Handlebars escaping it.
- **`shell.connect`** opens the stream when the page loads, and reopens it whenever it drops, deploys included.
- **`shell.base`** is the tenant's root, such as `/theatres/demo/`. Every URL in a template is relative to it (`shows/{{id}}`), so templates never mention tenants.
- **`shell.signals`**, put in `data-signals`, declares the page's signals from its signals class: each field with its default, plus an `errors` entry for each.

**You have:** a page that keeps itself up to date, for every viewer.

## Step 15. Who's watching

**A page can join presence as it connects.** What arriving at a show means is declared on the feature as a visit, guarded by the same `fan` rule as the page:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="watch" >}}

The show page binds it:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="page" >}}

- **The `Viewing` names the page's key, `showId`, alongside the actor.** Both are worked out from the request once, and handed on with what the rule found, here the fan, as an `Admitted(actor, key, found)`.
- **A visit is run when someone's page connects.** It's given the tenant's `scope`, the actor and the page's key, and, guarded by a rule like an operation, what the rule found: here the fan, so it needs no `when` on the sealed `Actor`. Someone the rule refuses opens nothing, and is reported as `VisitRefused`.
- **What it returns is closed when the page disconnects.** `join` returns the lease, so leaving the page leaves the show.
- **The view is given the same `Admitted`,** so the page knows whose seats are whose (next step).
- **A page mixes regions from any features** over its one stream: the header and seat map from the box office, and the basket from orders.
- **`subject = seats`** makes the page a 404 if the seat map is absent at first paint. It still renders, so one set of templates covers both.

Tests open the visit without a page: `tenant.open(boxOffice.watch, Actor.Fan(id), show)`.

## Step 16. Per-viewer detail

**Share the model; vary the view.** Your seats are amber, but the seat map is rendered once and shared. Each seat says who reserved it, and one CSS rule on each viewer's page colours theirs:

```html
<!-- shared seat map: SeatButton(seat, number, reservedBy) -->
<button id="seat-E7" data-reservedBy="{{reservedBy}}">7</button>

<!-- each viewer's page: ShowPageView(shell, show, viewer) -->
<style>[data-reservedBy="{{viewer}}"] { background: var(--mine) }</style>
```

Before varying the view, ask whether the browser already knows the difference.

**When what is read differs per viewer, key the region on them too.** "Reserved for you" is keyed on the show and the fan:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="basket" >}}

Those renders aren't shared, so keep it for when the data really differs. The [features example](https://github.com/http4k/fanbelt-examples/tree/master/features)'s grid pushes sharing furthest: a region per row, your own cursor kept in a browser signal, and everyone else's in one shared `<style>` region.

## Step 17. How a page stays live

**A region re-renders when something it read changes.** Each read records the topics it touched, and the region subscribes to them. When one is published, the region re-reads once, renders for each viewer, and sends HTML only to the screens where it changed. There's no subscription list to maintain.

### Bob opens the show: every concept, in order

1. **Open.** Bob's browser asks for `/theatres/demo/shows/<show>`.
2. **Read.** In one transaction, the page checks Bob may view it, and each region reads its state. The seat map reads this show's bookings, and so records the topic `bookings:<show>`.
3. **Paint.** The page's template renders every region, and Bob sees the seats.
4. **Connect.** Datastar asks the same URL for an event stream: one connection for the whole page. Bob joins `watching`, and every header on the show counts him.
5. **Catch up.** The page carries a digest of each region it painted, so a region that changed since is sent now, and one that didn't sends nothing.
6. **Listen.** The seat map now listens for `bookings:<show>`. Nothing more is sent to Bob until it's published.

### Ann reserves F12: every concept, in order

1. **Click.** Datastar posts to `shows/<show>/seats/F12/reserve`; the page's `<base>` makes that `/theatres/demo/shows/<show>/seats/F12/reserve`.
2. **Parse.** The lenses turn the path into a `ShowSeat`, and the cookie becomes `Actor.Fan(ann)`.
3. **Decide.** In one transaction, `reserve` finds F12 free, and Ann reserves it.
4. **Announce.** After commit, `bookings:<show>` is published.
5. **Answer.** Ann's POST gets a signals patch clearing any error. No HTML.
6. **Re-read.** Every region on this show that read its bookings re-reads, once, however many people are watching.
7. **Patch.** Each screen whose HTML changed, Ann's and Bob's alike, gets the new region down its stream, and Datastar morphs it into place.

**You have:** every concept on the show page.
