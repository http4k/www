package content.ecosystem.aether.reference.fanbelt.pages

import dev.forkhandles.values.parseOrNull
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Status.Companion.SEE_OTHER
import org.http4k.core.cookie.cookie
import org.http4k.core.then
import org.http4k.fanbelt.auth.Authenticated
import org.http4k.fanbelt.events.ReportFailures
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.tenancy.read
import org.http4k.filter.PolyFilters
import org.http4k.lens.Path
import org.http4k.lens.RequestKey
import org.http4k.lens.location
import org.http4k.lens.value
import org.http4k.routing.RoutingHttpHandler
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.template.HandlebarsTemplates
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

// region viewer
val principal = RequestKey.required<FanId>("fan")

val identified = Authenticated(principal) { request -> request.cookie("fan")?.value?.let { FanId.parseOrNull(it) } }

val asFan = { request: Request -> Actor.Fan(principal(request)) }
// endregion viewer

// region lenses
val showId = Path.value(ShowId).of("show")
val seat = Path.of("seat")
// endregion lenses

data class ShowSignals(val seat: String = "")

data class SeatButton(val seat: SeatRef, val number: Int, val reservedBy: String)

data class SeatRow(val label: Char, val seats: List<SeatButton>)

data class SeatMapView(val show: ShowId, val rows: List<SeatRow>) : ViewModel

data object ShowGoneView : ViewModel

data class ShowPageView(val shell: PageShell, val show: ShowId, val fan: FanId) : ViewModel

fun ShowPage(workspace: Workspace, boxOffice: BoxOfficeFeature, renderer: TemplateRenderer): Page {
    // region seats
    val seats = Region("seats", renderer, showId, boxOffice.seatMap, fallback = ShowGoneView) { map, _ ->
        if (map == null) return@Region ShowGoneView
        SeatMapView(map.show.id, map.seats.groupBy { it.seat.row }.map { (row, seats) ->
            SeatRow(row, seats.map { SeatButton(it.seat, it.seat.number, it.reservedBy?.toString().orEmpty()) })
        })
    }
    // endregion seats

    // region page
    return Page(
        workspace,
        Layout(listOf(seats), renderer, subject = seats, signals = ShowSignals()) { shell, (_, show, fan) -> ShowPageView(shell, show, fan.id) },
        Viewing(asFan, showId, boxOffice.fan, onConnect = boxOffice.watch),
    )
    // endregion page
}

fun BoxOfficeRoutes(workspace: Workspace, boxOffice: BoxOfficeFeature): RoutingHttpHandler = routes(
    // region routes
    "/shows/{show}/seats/{seat}/reserve" bind POST to workspace.execute(boxOffice.reserve, asFan) { Pick(showId(it), seat(it)) },
    "/shows/{show}/reserve" bind POST to workspace.execute(boxOffice.reserve, asFan, showId, reset = setOf(ShowSignals::seat)) { signals: ShowSignals, show -> Pick(show, signals.seat) },
    "/shows/{show}/release" bind POST to workspace.execute(boxOffice.releaseAll, asFan, input = showId),
    // endregion routes
    // region csv
    "/shows/{show}/seats.csv" bind GET to workspace.read(boxOffice.seatingPlan, asFan, showId) { map, _ ->
        Response(OK).header("content-type", "text/csv").body(map.seats.joinToString("") { "${it.seat},${it.reservedBy != null}\n" })
    },
    // endregion csv
)

fun App(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val boxOffice = BoxOfficeFeature()
    val workspace = Workspace(infra, "/theatres/{theatre}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    // region mount
    val oneTheatre = poly(
        listOf(BoxOfficeRoutes(workspace, boxOffice)),
        "/shows/{show}" bind ShowPage(workspace, boxOffice, renderer),
    )

    val home = poly("/" bind GET to { Response(SEE_OTHER).location(workspace.uri(TenantId.of("demo"))) })

    val app = PolyFilters.ReportTransaction(runtime.events)
        .then(ReportFailures(runtime.events))
        .then(poly(home, workspace.routes(identified.then(oneTheatre))))
    // endregion mount

    return Node(app, infra)
}
