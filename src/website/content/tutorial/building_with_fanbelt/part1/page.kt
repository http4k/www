// fold
package content.tutorial.building_with_fanbelt.part1

// unfold
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

// region views
data class SeatButton(val seat: SeatRef, val number: Int, val taken: Boolean)

data class SeatRow(val label: Char, val seats: List<SeatButton>)

data class SeatsView(val rows: List<SeatRow>) : ViewModel

data class ShowPageView(val shell: PageShell) : ViewModel
// endregion views

// region page
fun ShowPage(workspace: Workspace, renderer: TemplateRenderer): Page {
    val seats = Region("seats", renderer, BoxOfficeFeature.taken) { taken ->
        SeatsView(allSeats.groupBy { it.row }.map { (row, seats) ->
            SeatRow(row, seats.map { SeatButton(it, it.number, it in taken) })
        })
    }
    return Page(workspace, Layout(listOf(seats), renderer) { shell -> ShowPageView(shell) })
}
// endregion page
