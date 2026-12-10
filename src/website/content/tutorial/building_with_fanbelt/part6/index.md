---
title: "Live Apps with Fanbelt Part 6: Test it in a browser"
description: Run the same contract through the real app, in an emulated browser
weight: 6
series: Live Apps with Fanbelt
---

In this part the same contract runs through the real app: its routes, its pages and its stream, in an emulated browser. It still needs no server.

## Step 1. The browser driver

Create `UiBoxOfficeDriver.kt`:

{{< kotlin file="UiBoxOfficeDriver.kt" >}}

- **The app runs in memory,** on a `TestRuntime` with a `TestScheduler`. The scheduler runs each render when the test asks, so the test needs no sleeps.
- **`asFanbeltWebDriver` is a browser for each fan.** It runs Datastar's attributes: it posts on a click, keeps the stream open and puts each new render in place. It is a Selenium `WebDriver`, so you find elements as you do with Selenium.
- **Each fan gets their own cookie,** so the app sees two different fans.
- **`verdictAt`** reads the result of the last click from the error element: `Accepted` when it is empty, or `Rejected` with its message.
- **`seesTaken` reads the seat map,** as a fan sees it.

## Step 2. Run it

Run `./gradlew test`. The contract now runs twice: in memory, and through the app.

In the last part, it runs in a real browser.
