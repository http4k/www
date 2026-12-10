---
title: "Live Apps with Fanbelt Part 4: Many shows"
description: Give each show its own seats and its own audience, and run more than one theatre
weight: 4
series: Live Apps with Fanbelt
---

In this part the theatre has many shows, each with its own seats and its own audience. A reservation at one show changes the pages for that show and no other. The app also runs more than one theatre.

## Step 1. Shows

Change `domain.kt`:

{{< kotlin file="domain.kt" >}}

- **`ShowId` is the show's address,** such as `midnight-owls`.
- **`ShowSeat` is a seat at a show,** such as `midnight-owls:C4`. It is the booking's id, and the booking also keeps its `show`, to filter on.
- **`bookings(show)` reads only that show's bookings.** The filter runs in the database.

## Step 2. A key for each show

Change `feature.kt`:

{{< kotlin file="feature.kt" >}}

- **`bookings` and `watching` now take a key: the show.** `bookings.topic(show)` is a different topic for each show, so a reservation at one show reads and renders that show's pages again, and no others.
- **`Theatres` is a tenancy.** It says how to make a new theatre: here, with its shows. Each theatre has its own storage.

## Step 3. Two pages

Change `page.kt`:

{{< kotlin file="page.kt" >}}

- **`TheatrePage` lists the shows.** Its region has no key.
- **`ShowPage` takes its key from the URL** with the `showId` lens, and each of its regions reads that show. Everyone looking at one show shares one model.
- **The `yours` view gets the fan and the key.**

Create the templates for the list of shows:

{{< html file="TheatrePageView.hbs" >}}

{{< html file="ShowsView.hbs" >}}

The show page's templates now put the show in each URL:

{{< html file="ShowPageView.hbs" >}}

{{< html file="SeatsView.hbs" >}}

{{< html file="YoursView.hbs" >}}

## Step 4. Routes and theatres

Change `App.kt`:

{{< kotlin file="App.kt" >}}

`main` opens two theatres, each with its own shows.

## Step 5. Run it

Run `main`, and open `http://localhost:9000/theatres/demo/`. Open one show in two windows, and a different show in a third. Reserve a seat in the first window. The second window shows it, and the third doesn't change. Then open `http://localhost:9000/theatres/palace/`: a different theatre, with its own shows.

The app is complete. In the next three parts you test it, with one scenario that runs three ways.
