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
code_steps_title: From click to every screen
code_steps_lede: "A box office where fans race for seats. Five steps, all from the real examples - and every scenario runs in memory."
code_steps:
    -   title: Say what changed
        description: "A **state** is a named read. A **rule** decides who may act - here, only a fan may reserve a seat, and everyone else is denied. An **operation** checks its rule, changes facts in one transaction, and names the topic of what it changed - here, the bookings for one show."
        file: BoxOfficeFeature.kt
        snippet: |
            class BoxOfficeFeature(clock: Clock) : Feature<BoxOffice, Actor>(...) {

                val bookings by state(ShowId) { boxOffice, id ->
                    boxOffice.bookings(id)
                }

                val fan by rule { _, actor ->
                    if (actor is Actor.Fan) Allowed(actor) else Denied
                }

                val reserve by operation(fan) { boxOffice, actor, pick: ShowSeat, fan ->
                    val reservedBy = boxOffice.booking(pick)?.fan
                    if (reservedBy != null && reservedBy != fan.id)
                        return@operation Rejected(
                            seatField, "Someone just took ${pick.seat}"
                        )
                    boxOffice.reserve(pick, fan.id)
                    Changes.of(bookings.topic(pick.show))
                }
            }
        alt: The box office feature, with a state, a rule and an operation
    -   title: Put it on a live page
        description: "A **region** shows one state and re-renders when it changes. A **page** serves the first paint and the stream on one URL, and a POST runs the operation."
        file: ShowPage.kt
        snippet: |
            val seats = Region("seats", renderer, showId, boxOffice.seatMap) { map, _ ->
                SeatMapView(map.show.id, rowsOf(map.seats))
            }

            val showPage = Page(
                workspace,
                Layout(listOf(header, seats, basket), renderer) { shell, (_, show, fan) ->
                    ShowPageView(shell, show, fan.id)
                },
                Viewing(asFan, showId, boxOffice.fan, onConnect = boxOffice.watch),
            )

            "/shows/{show}/seats/{seat}/reserve" bind POST to
                workspace.execute(boxOffice.reserve, asFan) {
                    ShowSeat(showId(it), seat(it))
                }
        alt: A region, a page and a route for the show
        status: "&#8644; Live over one SSE stream"
    -   title: Write the scenario once
        description: "A **contract** describes what fans see, in the app's own language. It knows nothing about how it is driven."
        file: SeatingContract.kt
        snippet: |
            interface SeatingContract {
                val driver: BoxOfficeDriver

                @Test
                fun `a seat reserved by one fan shows as taken for everyone watching`() {
                    val ann = driver.fan("ann")
                    val bob = driver.fan("bob")
                    bob.watches(SHOW)

                    assertThat(ann.reserved(SHOW, F12), equalTo(Verdict.Accepted))

                    eventually {
                        assertThat(bob.sees(SHOW).taken, equalTo(setOf(F12)))
                    }
                }
            }
        alt: A contract test where one fan sees another take a seat
    -   title: Run it three ways
        description: "The same scenarios through the **domain**, an **emulated browser** and a real **Chromium**. The domain runs take milliseconds."
        file: BoxOfficeTests.kt
        snippet: |
            class BoxOfficeDomainTest : BoxOfficeContract {
                override val driver = DomainBoxOfficeDriver()
            }

            class BoxOfficeUiTest : BoxOfficeContract {
                override val driver = UiBoxOfficeDriver()
            }

            class BoxOfficePlaywrightTest : BoxOfficeContract, PortBasedTest {
                override val driver = PlaywrightBoxOfficeDriver()
            }
        alt: The contract run by a domain, an emulated browser and a Playwright driver
        status: "&#10003; 8 scenarios &#215; 3 drivers"
        status_kind: pass
    -   title: Scale out
        description: "Develop and test on **one node, in memory**. In production, use **Postgres** for storage and **Redis** for the bus and presence. Your features, pages and tests do not change."
        file: main.kt
        snippet: |
            // One node, in memory: for development and every test
            val storage = InMemoryDocumentStorage()

            App(runtime, { AppInfra(it, storage) })
                .asServer(Jetty(8000)).start()

            // Many nodes: Postgres for storage, Redis for the bus and presence
            val storage = PostgresDocumentStorage(database(), json)
            val redis = RedisClient.create(REDIS_URL)

            App(runtime, { runtime ->
                AppInfra(
                    runtime, storage,
                    RedisTransport(redis), RedisPresenceBackend(redis), ENV
                )
            }).asServer(Jetty(8000)).start()
        alt: The same app on one node in memory, and on many nodes over Postgres and Redis
        status: "&#8644; Any node, any request"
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
