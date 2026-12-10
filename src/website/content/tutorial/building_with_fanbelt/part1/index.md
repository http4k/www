---
title: "Live Apps with Fanbelt Part 1: A live page"
description: Build a seat map that changes in every open browser when someone clicks a seat
weight: 1
series: Live Apps with Fanbelt
---

In this tutorial you build a box office. Fans pick seats for a show, and everyone looking at the show sees each seat go, in their own browser, as it happens. At the end of each part you have an app that runs.

In this part you build the smallest live app: one show, a seat map, and a click that reserves a seat for everyone watching.

## Pre-requisites

- JDK 21 or greater, and a Gradle project for Kotlin.
- An familiarisation with [Fanbelt](/ecosystem/aether/reference/fanbelt) concepts.
- Until v7, Fanbelt is only available through the [http4k Enterprise Edition](/enterprise)

## Step 1. Set up the project

```kotlin
dependencies {
    {{< http4k_bom "ee" >}}
    implementation("org.http4k:http4k-fanbelt")
    implementation("org.http4k:http4k-template-handlebars")
    implementation("org.http4k:http4k-server-jetty")
}
```

Put every Kotlin file in this tutorial in `src/main/kotlin/boxoffice/`, and start each one with `package boxoffice`. Put every template in `src/main/resources/boxoffice/`. http4k finds a template by the name of its view model: `boxoffice.SeatsView` renders `boxoffice/SeatsView.hbs`.

## Step 2. The domain

Create `domain.kt`:

{{< kotlin file="domain.kt" >}}

- **`SeatRef` is a value type.** It accepts only a seat that exists, such as `C4`, so the rest of the app never handles raw text.
- **`Booking` is a row.** Fanbelt stores each row as a JSON document, keyed by its `id`.
- **`BoxOffice` is your logic.** It gets the tables for one transaction, and it reads and writes the bookings.

## Step 3. The feature

Create `feature.kt`:

{{< kotlin file="feature.kt" >}}

A feature says what people can see and what they can do.

- **`taken` is a state: a read with a name.** Its name is also its **topic**, which is how Fanbelt says "this state changed".
- **`reserve` is an operation: a change.** It writes in a transaction, and it ends with the topics it changed. After the transaction commits, Fanbelt tells every page that shows `taken` to read it again.

## Step 4. The page

Create `page.kt`:

{{< kotlin file="page.kt" >}}

- **A region is a live part of a page.** It shows one state through a view model. When the state changes, the region renders again and sends the new HTML to every browser that shows it.
- **A page is one URL.** It sends the first render, and then the browser asks the same URL for a stream that carries each new render.

Create the two templates. The page:

{{< html file="ShowPageView.hbs" >}}

And the region:

{{< html file="SeatsView.hbs" >}}

The browser side is [Datastar](https://data-star.dev), a small script that gives HTML attributes behaviour:

- **`data-init="{{shell.connect}}"`** opens the page's stream when it loads.
- **`data-on:click="@post('…')"`** posts to the server when you click.
- **`id="seats"`** is how Datastar finds where to put the next render of the region. The template's first element must carry the region's id.

## Step 5. The app

Create `App.kt`:

{{< kotlin file="App.kt" >}}

- **The route binds `reserve` to a POST.** The path lens turns `C4` into a `SeatRef`, and text such as `Z9` gets a 400.
- **The workspace puts each theatre at its own URL.** A theatre is a **tenant**: it has its own storage, and code in one theatre can't see another. Here there is only `demo`.
- **`Node` is the server.** It holds the app and the storage, and it starts them both.

## Step 6. Run it

Run `main`, and open `http://localhost:9000/theatres/demo/` in two browsers. Click a seat in one. It turns grey in both.

The click posted to `reserve`. The operation wrote the booking and named the topic `taken`. The seat map in each browser read `taken` again, rendered, and Datastar put the new HTML in place. The [overview](/ecosystem/aether/reference/fanbelt/#how-it-works) follows that loop step by step.

Anyone can take any seat, and nobody can give one back. In the next part you make it right.
