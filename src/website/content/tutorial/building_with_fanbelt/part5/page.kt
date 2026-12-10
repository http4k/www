// fold
package content.tutorial.building_with_fanbelt.part5

// unfold
import org.http4k.fanbelt.page.Admitted
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.lens.Path
import org.http4k.lens.value
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

val showId = Path.value(ShowId).of("show")
val seat = Path.value(SeatRef).of("seat")

// region views
data class ShowsView(val shows: List<Show>) : ViewModel

data class TheatrePageView(val shell: PageShell) : ViewModel

data class SeatButton(val seat: SeatRef, val number: Int, val fan: String)

data class SeatRow(val label: Char, val seats: List<SeatButton>)

data class SeatsView(val show: ShowId, val rows: List<SeatRow>) : ViewModel

data class YoursView(val show: ShowId, val seats: List<SeatRef>) : ViewModel

data class WatchingView(val names: List<String>) : ViewModel

data class ShowSignals(val seat: String = "")

data class ShowPageView(val shell: PageShell, val title: String, val fan: FanId) : ViewModel
// endregion views

// region theatrePage
fun TheatrePage(workspace: Workspace, renderer: TemplateRenderer): Page {
    val shows = Region("shows", renderer, BoxOfficeFeature.shows) { shows -> ShowsView(shows) }
    return Page(workspace, Layout(listOf(shows), renderer) { shell -> TheatrePageView(shell) }, Viewing(::fan))
}
// endregion theatrePage

// region showPage
fun ShowPage(workspace: Workspace, renderer: TemplateRenderer): Page {
    val seats = Region("seats", renderer, showId, BoxOfficeFeature.bookings) { bookings, show ->
        val holders = bookings.associate { it.id.seat to it.fan.toString() }
        SeatsView(show, allSeats.groupBy { it.row }.map { (row, seats) ->
            SeatRow(row, seats.map { SeatButton(it, it.number, holders[it].orEmpty()) })
        })
    }
    val yours = Region("yours", renderer, showId, BoxOfficeFeature.bookings) { bookings, fan: FanId, show ->
        YoursView(show, bookings.filter { it.fan == fan }.map { it.id.seat }.sortedBy { it.value })
    }
    val watching = Region("watching", renderer, showId, BoxOfficeFeature.watching) { here, _ ->
        WatchingView(here.keys.map { it.name }.sorted())
    }

    val layout = Layout(listOf(seats, yours, watching), renderer, signals = ShowSignals()) { shell, (fan, show): Admitted<FanId, ShowId, Unit> ->
        ShowPageView(shell, show.value, fan)
    }
    return Page(workspace, layout, Viewing(::fan, showId, BoxOfficeFeature.watch))
}
// endregion showPage
