package content.ecosystem.aether.reference.fanbelt.testing

import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.cookie.Cookie
import org.http4k.core.cookie.cookie
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.lens.Path
import org.http4k.lens.value
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.template.HandlebarsTemplates
import org.http4k.template.ViewModel

val showId = Path.value(ShowId).of("show")
val seatRef = Path.value(SeatRef).of("seat")

val asFan = { request: Request -> Actor.Fan(FanId.parse(request.cookie("fan")!!.value)) }

fun fanCookie(fan: Actor.Fan) = Cookie("fan", fan.id.toString(), path = "/")

val SEATS = listOf("A1", "A2", "A3").map(SeatRef::of)

data class SeatButton(val seat: SeatRef, val fan: String)

data class SeatsView(val show: ShowId, val seats: List<SeatButton>) : ViewModel

data class ShowPageView(val shell: PageShell) : ViewModel

fun App(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val boxOffice = BoxOfficeFeature(runtime.random)
    val workspace = Workspace(infra, "/theatres/{theatre}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    val seats = Region("seats", renderer, showId, boxOffice.bookings) { bookings, show ->
        val holders = bookings.associate { it.id.seat to it.fan.toString() }
        SeatsView(show, SEATS.map { SeatButton(it, holders[it].orEmpty()) })
    }
    val showPage = Page(
        workspace,
        Layout(listOf(seats), renderer) { shell -> ShowPageView(shell) },
        Viewing(asFan, showId, boxOffice.fan, onConnect = boxOffice.watch),
    )

    val theatre = poly(
        listOf(routes("/shows/{show}/seats/{seat}/reserve" bind POST to workspace.execute(boxOffice.reserve, asFan) { ShowSeat(showId(it), seatRef(it)) })),
        "/shows/{show}" bind showPage,
    )
    return Node(workspace.routes(theatre), infra)
}
