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

- **The workspace finds the tenant** from the URL, and the operation runs in that tenant.
- **The actor is a function of the request.** Here it's an anonymous cookie the app sets on its home page. A real app authenticates with http4k: see [authentication](/howto/secure_a_fanbelt_app/#authentication).
- **The input comes from the path lenses,** so "12F" is a 400 before the operation runs.

When the operation is `Rejected`, the route sets the `errors.seat` signal for this viewer only, and the page shows it: `<p class="error" data-show="$errors.seat" data-text="$errors.seat"></p>`. Otherwise the route answers with no UI at all. The page changes because regions re-render, for everyone at once, the person who clicked included. The other answers are in [routes](/ecosystem/aether/reference/fanbelt/reference/#routes).

**You have:** a way for the browser to act.

## Step 13. Regions

**A region is a live part of a page, showing one state.** It has a view model, a function from the state's model to it, and a template:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/view/views.kt" region="showsView" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/TheatrePage.kt" region="shows" >}}

```html
<div id="shows">
  <ul>{{#each shows}}<li><a href="shows/{{id}}">{{title}}</a></li>{{/each}}</ul>
</div>
```

- **The model is read once,** and shared by everyone watching. If it's equal to the last one, nothing is sent, so models are data classes.
- **The template's root element carries the region's id.** That's how Datastar knows where to morph the next version in. http4k finds the template by the view model's name: `ShowsView` renders `ShowsView.hbs`.

The seat map is one per show, so its region takes a key from the request, with the same lens the routes use:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="seats" >}}

Everyone watching one show shares one model. When the show is gone, the model is `null`, and the view renders a "gone" view with the same id. Keys, topics and absence are in [regions](/ecosystem/aether/reference/fanbelt/reference/#regions).

**You have:** one state, rendered, for each thing it's about.

## Step 14. Pages

**A page is one route for the first render and the stream.**

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/view/views.kt" region="theatrePageView" >}}

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/TheatrePage.kt" region="theatrePage" >}}

The `Layout` is what the page draws, and the `Viewing` is who may view it: the actor from the request, and the rule they must pass. The page template is given the `PageShell`:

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
- **`shell.connect`** opens the stream when the page loads, and reopens it whenever it drops.
- **`shell.base`** is the tenant's root, such as `/theatres/demo/`, so every URL in a template is relative (`shows/{{id}}`), and templates never mention tenants.

See [pages](/ecosystem/aether/reference/fanbelt/reference/#pages).

**You have:** a page that keeps itself up to date, for every viewer.

## Step 15. Who's watching

**A page can join presence as it connects.** Declare what arriving at a show means on the feature, as a visit guarded by the same `fan` rule as the page:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/feature/BoxOfficeFeature.kt" region="watch" >}}

The show page binds it:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="page" >}}

- **The `Viewing` names the page's key, `showId`,** beside the actor and the rule.
- **The visit runs when the page connects.** `join` returns the lease, so leaving the page leaves the show.
- **The page mixes regions from both features** over its one stream: the header and seat map from the box office, and the basket from orders.
- **`subject = seats`** makes the page a 404 when the show doesn't exist.

Tests open the visit without a page: `tenant.open(boxOffice.watch, Actor.Fan(id), show)`.

## Step 16. Per-viewer detail

**Share the model; vary the view.** Your seats are amber, but the seat map is rendered once and shared. Each seat says who reserved it, and one CSS rule on each viewer's page colours theirs:

```html
<!-- shared seat map: SeatButton(seat, number, reservedBy) -->
<button id="seat-E7" data-reservedBy="{{reservedBy}}">7</button>

<!-- each viewer's page: ShowPageView(shell, show, viewer) -->
<style>[data-reservedBy="{{viewer}}"] { background: var(--mine) }</style>
```

**When what is read differs per viewer, key the region on them too.** "Reserved for you" is keyed on the show and the fan:

{{< kotlin file="../../../ecosystem/aether/reference/fanbelt/code/boxoffice/web/ShowPage.kt" region="basket" >}}

Those renders aren't shared, so keep it for when the data really differs.

## Step 17. Try it

Run the box office, and open one show in two browsers. Reserve a seat in one, and watch it go in the other. The [overview](/ecosystem/aether/reference/fanbelt/#how-it-works) follows that click through every concept, from the POST to the patch in each browser.

**You have:** every concept on the show page.
