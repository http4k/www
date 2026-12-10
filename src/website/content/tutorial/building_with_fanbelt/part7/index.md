---
title: "Live Apps with Fanbelt Part 7: Test it in Chromium"
description: Run the same contract in a real browser, with Playwright
weight: 7
series: Live Apps with Fanbelt
---

In this part the same contract runs in a real browser: Chromium, driven by Playwright. It tests what only a real browser does, such as the real Datastar script and the real stream.

## Step 1. Set up Playwright

Add the dependency:

```kotlin
dependencies {
    testImplementation("org.http4k:http4k-testing-playwright")
}
```

Playwright downloads Chromium the first time it runs.

## Step 2. The Playwright driver

Create `PlaywrightBoxOfficeDriver.kt`:

{{< kotlin file="PlaywrightBoxOfficeDriver.kt" >}}

- **The app runs on a real server,** on any free port, with the real runtime.
- **`Http4kBrowser` opens pages on that server,** and `newPage` gives each fan a page with their own cookie.
- **The test closes the browser and the server** after each scenario.

## Step 3. Run it

Run `./gradlew test`. The contract now runs three ways: in memory, in an emulated browser, and in Chromium. Write each new scenario once, in the contract, and it runs in all three.

## Where to next

- **[The overview](/ecosystem/aether/reference/fanbelt/)** explains how Fanbelt works.
- **[The reference](/ecosystem/aether/reference/fanbelt/reference/)** has the API of every concept, including what this tutorial left out: background jobs, many nodes, and failure events.
- **[The how-to guides](/howto/)** have common patterns: [securing an app](/howto/secure_a_fanbelt_app/), [live UI](/howto/build_live_ui_with_fanbelt/), [other systems](/howto/integrate_fanbelt_with_other_systems/), [observing an app](/howto/observe_a_fanbelt_app/) and [production](/howto/run_fanbelt_in_production/).
