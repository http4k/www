// fold
package content.tutorial.building_with_fanbelt.part3

// unfold
import org.http4k.fanbelt.page.Admitted
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

// region views
data class SeatButton(val seat: SeatRef, val number: Int, val fan: String)

data class SeatRow(val label: Char, val seats: List<SeatButton>)

data class SeatsView(val rows: List<SeatRow>) : ViewModel

data class YoursView(val seats: List<SeatRef>) : ViewModel

data class WatchingView(val names: List<String>) : ViewModel

data class ShowSignals(val seat: String = "")

data class ShowPageView(val shell: PageShell, val fan: FanId) : ViewModel
// endregion views

// region page
fun ShowPage(workspace: Workspace, renderer: TemplateRenderer): Page {
    val seats = Region("seats", renderer, BoxOfficeFeature.bookings) { bookings ->
        val holders = bookings.associate { it.id to it.fan.toString() }
        SeatsView(allSeats.groupBy { it.row }.map { (row, seats) ->
            SeatRow(row, seats.map { SeatButton(it, it.number, holders[it].orEmpty()) })
        })
    }
    // region yours
    val yours = Region("yours", renderer, BoxOfficeFeature.bookings) { bookings, fan: FanId ->
        YoursView(bookings.filter { it.fan == fan }.map { it.id }.sortedBy { it.value })
    }
    // endregion yours
    // region watchingRegion
    val watching = Region("watching", renderer, BoxOfficeFeature.watching) { here ->
        WatchingView(here.keys.map { it.name }.sorted())
    }
    // endregion watchingRegion

    val layout = Layout(listOf(seats, yours, watching), renderer, signals = ShowSignals()) { shell, (fan): Admitted<FanId, Unit, Unit> -> ShowPageView(shell, fan) }
    return Page(workspace, layout, Viewing(::fan, BoxOfficeFeature.watch))
}
// endregion page
