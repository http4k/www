---
title: "Live Apps with Fanbelt Part 2: Make it right"
description: Know who each fan is, let one fan win each seat, and let fans give seats back
weight: 2
series: Live Apps with Fanbelt
---

In part 1 anyone could take any seat, and nobody could give one back. In this part each fan gets an identity, a seat goes to the first fan who clicks it, and a fan can release their own seats.

## Step 1. Who each fan is

Fanbelt doesn't authenticate anyone: that is your app's job, with ordinary http4k. Here a cookie gives each browser an anonymous id. Create `fans.kt`:

{{< kotlin file="fans.kt" >}}

`EnsureFan` gives a browser without the cookie a new id, and sends it back to the page. `fan` reads the id from each request.

## Step 2. Who holds each seat

Change `domain.kt`. A booking now records its fan, and the box office can find and release a booking:

{{< kotlin file="domain.kt" >}}

`FanId` is a value type too. `seatField` names the field that an error is shown against.

## Step 3. Rules and refusals

Change `feature.kt`:

{{< kotlin file="feature.kt" >}}

- **The feature's second type is its actor:** who does each operation. Here it is the fan, so each operation gets the `FanId` of the fan who clicked.
- **`reserve` refuses a seat someone else holds.** `Rejected` carries a message that the page shows to that fan only. Two fans can click one seat at the same moment, but a theatre's writes never overlap, so the second fan always sees the first fan's booking.
- **`yourBooking` is a rule.** It decides who may act on a seat, and it hands the booking it found to the operation. A fan with no booking gets `Rejected`. A fan who tries to release someone else's seat gets `Denied`, a 403, because the page never offers them that button.
- **`release` names its rule,** so its block runs only when the rule allows it.

Rules are your security. Anyone can send a POST by hand, so refuse in the rule. The page only hides the button.

## Step 4. Your seats, and errors

Change `page.kt`:

{{< kotlin file="page.kt" >}}

- **The seat map is the same for everyone.** Each seat carries the id of the fan who holds it, and each fan's page colours their own seats with one CSS rule.
- **`yours` lists your seats.** All fans share one model, the bookings, and the view picks the seats of whoever is looking.
- **`Viewing(::fan)`** tells the page how to find the fan for each request.
- **`ShowSignals`** declares the page's signals: small pieces of state in the browser. A `Rejected` on `seatField` sets `$errors.seat`.

Change the templates. The page shows the error, colours your seats and adds the `yours` region:

{{< html file="ShowPageView.hbs" >}}

Each seat says who holds it:

{{< html file="SeatsView.hbs" >}}

Create the template for your seats:

{{< html file="YoursView.hbs" >}}

## Step 5. The routes

Change `App` in `App.kt`. It binds `release`, gives each operation the fan, and puts `EnsureFan` in front:

{{< kotlin file="App.kt" region="app" >}}

## Step 6. Run it

Run `main`, and open the page in two browsers: one normal window and one private window, so that each is a different fan. Reserve a seat in one. It shows in orange there, and in grey in the other. Click the same seat in the second window, and it says "Someone just took" that seat. Release it in the first window, and it is free in both.

In the next part, the page shows who else is watching.
