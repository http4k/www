---
title: "Live Apps with Fanbelt Part 3: Who's here"
description: Show who is looking at the show, as fans come and go
weight: 3
series: Live Apps with Fanbelt
---

In this part the page shows who else is looking at the show. The list changes when someone opens the page, and again when they close it.

## Step 1. A name for each fan

Add a name to `FanId` in `domain.kt`, so the page can show someone:

{{< kotlin file="domain.kt" region="fan" >}}

## Step 2. Presence

Add a presence and a visit to `BoxOfficeFeature` in `feature.kt`:

{{< kotlin file="feature.kt" region="watching" >}}

- **A presence is the third kind of state:** who is here now. You read it as you read any state, and it has a topic too.
- **It isn't stored.** A fan is in it while their page is open. Joining and leaving publish its topic, as an operation does.
- **A visit runs when a page connects, and returns what to undo when it disconnects.**
- **`join` puts the fan in `watching`, and gives back a `Subscription` that takes them out again.** `watch` returns it, so when the fan closes the page, Fanbelt closes it, and the fan leaves.

## Step 3. Show who is watching

Change `page.kt`:

{{< kotlin file="page.kt" >}}

- **The `watching` region shows the presence.** Its model is each fan who is here.
- **`Viewing(::fan, BoxOfficeFeature.watch)`** runs the visit when each page connects.

Add the region to the page template:

{{< html file="ShowPageView.hbs" >}}

Create its template:

{{< html file="WatchingView.hbs" >}}

## Step 4. Run it

Run `main`, and open the page in a normal window and a private window. Each lists two fans. Close one, and a few seconds later the other lists one.

So far the theatre has one show. In the next part it has many, and each one updates on its own.
