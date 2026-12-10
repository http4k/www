---
layout: howto
title: "Build live UI with Fanbelt"
description: Recipes for live and per-viewer UI patterns in Fanbelt apps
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

The recipes on this page share one small app: a team's todo list. Each tenant is one team, and `TodoFeature` holds its todos. `viewer` is the `RequestKey` that your authentication filter fills with who is signed in ([Secure a Fanbelt app](/howto/secure_a_fanbelt_app/#authentication) shows how).

### Create, then go there

The operation returns the new id as its result:

{{< kotlin file="todos.kt" region="add" >}}

The route answers with `GoTo`:

{{< kotlin file="routes.kt" region="add" >}}

Only the person who acted moves; everyone else sees the new todo appear. A route can't redirect, because Datastar posts with `fetch`. In tests, `outcome.accepted()` reads the result.

### Per-viewer, short-lived state

Cursors, "typing…", "editing…": carry them in presence, which already knows when a viewer leaves. Here, each viewer carries the todo they are editing. The page's `Viewing` joins them to the presence when they arrive:

{{< kotlin file="todos.kt" region="editing" >}}

{{< kotlin file="routes.kt" region="viewing" >}}

The browser posts to this route when the viewer starts to edit a todo:

{{< kotlin file="routes.kt" region="editing" >}}

- **The page's rule guards the route too.** Only someone already present can carry a value, and a viewer joins in the page's `onConnect`, after its rule has let them in. Anyone else's post is refused with a 404 and reported as `CarryRefused`, whichever node it lands on.
- **One value per presence state.** For several things that change separately, declare a presence state for each.
- **For "typing…",** carry when it lapses (an `InstantValue`), and read it with `ctx.stale(at = until)`.
- **A soft lock others must respect is stored data,** not presence: a row with an expiry, checked in the operation.

### Validation as you type

An operation that checks and changes nothing:

{{< kotlin file="todos.kt" region="checkTitle" >}}

{{< kotlin file="routes.kt" region="check" >}}

```html
<input data-bind:title data-on:input__debounce.300ms="@post('todos/check')">
```

Share the check with the real operation, so the two can't disagree. Here, `add` and `checkTitle` both call `todoTitle`:

{{< kotlin file="todos.kt" region="todoTitle" >}}

### Growing lists

"Show more" is a link. Put the window in the URL and the region's key:

{{< kotlin file="routes.kt" region="show" >}}

{{< kotlin file="routes.kt" region="newest" >}}

```html
{{#if more}}<a href="todos?show={{more}}">Show more</a>{{/if}}
```

For true paging, use a cursor (`?before=…`) instead.

### Watch coarse, read narrow

An operation publishes what it knows: `add` knows a todo was added, not which windows of the list are open. So the stored state is coarse, the list's count. A region that shows a window reads narrowly instead: a derived state keyed by the window watches the count and asks the domain for only the todos it shows.

{{< kotlin file="todos.kt" region="newest" >}}

- **A stored state of every todo would read the whole list** on every add. The window's read grows with the window instead.
- **Every `ctx.domain` read is paired with a `ctx.watch`.** Miss one and the test tenant fails the step that changed it.
- **A filter on part of the id needs that part stored as a field of its own.** A filter on a stored field runs in the database; filtering the id's text in Kotlin reads the whole table.

### Smooth navigation

Every view is a URL. Make full page loads seamless with View Transitions:

```css
@view-transition { navigation: auto; }
```

### Browser-only UI state

Signals whose names start with `_` stay in the browser:

```html
<body data-signals="{_palette: false}" data-on:keydown__window="evt.metaKey && evt.key === 'k' && ($_palette = !$_palette)">
  <dialog data-show="$_palette">…</dialog>
```

Anything the server renders from goes in the URL instead.

### File uploads

Post the form as multipart, `@post('attachments', {contentType: 'form'})`, read the parts with http4k's multipart lenses in a request-only route, and pass the result to an operation. Store large files elsewhere and keep a reference in the row.

### Islands

A rich widget (a chart, a map) can be a web component inside a region, fed by attributes. When the region re-renders, the morph updates the attributes and the component redraws. Mark it `data-ignore-morph` if it owns its own children.
