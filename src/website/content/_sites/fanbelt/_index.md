---
sitemap:
    disable: true
title: "http4k Fanbelt"
tagline: "Live apps. Without the SPA."
layout: "product"
type: "product"
subdomain: fanbelt
tier: community
coming_soon: true
description: "Build live, multi-user web apps on http4k. The server holds the state, every screen updates for everyone looking at it, and every scenario runs **in memory** - from the domain to a real browser."
navigation:
    -   name: datastar
        title: Datastar
        url: https://data-star.dev
    -   name: orion
        title: The Orion technique
        url: https://orion-tour.pages.dev/
    -   name: http4k
        title: http4k
        url: https://http4k.org
features:
    -   title: One copy<br>of the state
        icon: testability
        colour: blue
        description: "The server holds the state, and the browser renders it. **No client store**, no cache, no API shaped for the client and no sync protocol to keep two models in step."
    -   title: Multiplayer<br>by default
        icon: supportive
        colour: green
        description: "Every open page shows what changed, for **everyone** looking at it. Your own change reaches you the same way as everyone else's."
    -   title: Say what changed,<br>not how
        icon: footprint
        colour: indigo
        description: "An operation names the **topics** it touched. Every region that read them re-renders. Duplicated or reordered messages do no harm, because every render reads the current state."
    -   title: Rules are the<br>boundary
        icon: support
        colour: violet
        description: "Every action ends **Accepted**, **Rejected**, **Denied** or **Hidden**, decided on the server. Pages, routes and operations all ask the same rule."
    -   title: Tested without<br>a browser
        icon: testability
        colour: red
        description: "A **TestTenant** runs your features in memory on a clock you control - and fails any change that forgets to say what changed."
    -   title: One contract,<br>three drivers
        icon: supportive
        colour: orange
        description: "Write each scenario **once**. Run it through the domain, an emulated **Datastar** browser and a real **Chromium** - the same assertions every time."
    -   title: Multi-tenant<br>by design
        icon: footprint
        colour: pink
        description: "Every request belongs to one **tenant**: a theatre, a team, an organisation. Your code is handed that tenant's storage and **can't choose another**."
    -   title: Stateless<br>nodes
        icon: support
        colour: cyan
        description: "Start on one node in memory. Add **Postgres** and **Redis** for a shared bus and presence, and any node serves any request. Nothing else changes."
post_features_partial: product/code_steps.html
code_steps_title: From click to every screen
code_steps_lede: "A box office where fans race for seats. Five steps, all from the real examples - and every scenario runs in memory."
code_steps:
    -   title: Say what changed
        description: "A **state** is a named read. An **operation** changes facts in one transaction, and names the topic of what it changed - here, the bookings for one show."
        file: BoxOfficeFeature.kt
        image: fanbelt-step1.webp
        alt: The box office feature, with a state, a rule and an operation
    -   title: Put it on a live page
        description: "A **region** shows one state and re-renders when it changes. A **page** serves the first paint and the stream on one URL, and a POST runs the operation."
        file: ShowPage.kt
        image: fanbelt-step2.webp
        alt: A region, a page and a route for the show
        status: "&#8644; Every region kept live over one SSE stream"
    -   title: Write the scenario once
        description: "A **contract** describes what fans see, in the app's own language. It knows nothing about how it is driven."
        file: SeatingContract.kt
        image: fanbelt-step3.webp
        alt: A contract test where one fan sees another take a seat
    -   title: Run it three ways
        description: "The same scenarios through the **domain**, an **emulated browser** and a real **Chromium**. The domain runs take milliseconds."
        file: BoxOfficeTests.kt
        image: fanbelt-step4.webp
        alt: The contract run by a domain, an emulated browser and a Playwright driver
        status: "&#10003; 8 scenarios &#215; 3 drivers"
        status_kind: pass
    -   title: Scale out
        description: "Develop and test on **one node, in memory**. In production, use **Postgres** for storage and **Redis** for the bus and presence. Your features, pages and tests do not change."
        file: main.kt
        image: fanbelt-step5.webp
        alt: The same app on one node in memory, and on many nodes over Postgres and Redis
        status: "&#8644; Stateless nodes: any node serves any request"
showcase:
    -   title: See it live
        tabs:
            -   label: The box office
                image: fanbelt-boxoffice.webp
                alt: The box office example, with a live seat map and who is watching
            -   label: The marble diagram
                image: fanbelt-marbles.webp
                alt: A marble diagram of two fans going for the same seat
email_form_id: c6f89bd51f
---
