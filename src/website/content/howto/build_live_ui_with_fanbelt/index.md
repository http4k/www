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

[Fanbelt](/ecosystem/aether/reference/fanbelt/) is part of http4k Enterprise Edition. Its `-ee` releases come from [Enterprise Maven](/ecosystem/enterprise/reference/repository/). The [reference](/ecosystem/aether/reference/fanbelt/reference/) has the API.

### Create, then go there

The operation returns the new id as its result, and the route answers with `GoTo`:

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/rooms/RoomPages.kt" region="create" >}}

Only the person who acted moves; everyone else sees the new room appear. A route can't redirect, because Datastar posts with `fetch`. In tests, `outcome.accepted()` reads the result.

### Per-viewer, short-lived state

Cursors, "typing…": carry them in presence, which already knows when a viewer leaves.

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/grid/GridFeature.kt" region="here" >}}

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/grid/GridRoutes.kt" region="cursor" >}}

- **The page's rule guards the route too.** Only someone already present can carry a value, and a viewer joins in the page's `onConnect`, after its rule has let them in. Anyone else's post is refused with a 404 and reported as `CarryRefused`, whichever node it lands on.
- **One value per presence state.** For several things that change separately, declare a presence state for each.
- **For "typing…",** carry when it lapses (an `InstantValue`), and read it with `ctx.stale(at = until)`.
- **A soft lock others must respect is stored data,** not presence: a row with an expiry, checked in the operation.

### Validation as you type

An operation that checks and changes nothing:

{{< kotlin file="validation.kt" region="checkTitle" >}}

{{< kotlin file="validation.kt" region="route" >}}

```html
<input data-bind:title data-on:input__debounce.300ms="@post('todos/check')">
```

Share the check (`todoTitle`) with the real operation, so the two can't disagree.

### Growing lists

"Show more" is a link. Put the window in the URL and the region's key:

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/notes/NotesPage.kt" region="show" >}}

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/notes/NotesPage.kt" region="newest" >}}

```html
{{#if more}}<a href="notes?show={{more}}">Show more</a>{{/if}}
```

For true paging, use a cursor (`?before=…`) instead.

### Watch coarse, read narrow

An operation publishes what it knows: `post` knows a note was added, not which windows of the board are open. So the stored state is coarse, the board's count. A region that shows a window reads narrowly instead: a derived state keyed by the window watches the count and asks the domain for only the notes it shows.

{{< kotlin file="../../ecosystem/aether/reference/fanbelt/code/features/notes/NotesFeature.kt" region="newest" >}}

- **A stored state of every note would read the whole board** on every post. The window's read grows with the window instead.
- **Every `ctx.domain` read is paired with a `ctx.watch`.** Miss one and the test tenant fails the step that changed it.
- **A filter on a field inside the id needs the field stored on its own.** `Cell::row eq number` runs in the database; filtering the id's text in Kotlin reads the whole table.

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
