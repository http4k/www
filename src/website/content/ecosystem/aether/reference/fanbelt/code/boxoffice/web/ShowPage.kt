package content.ecosystem.aether.reference.fanbelt.code.boxoffice.web

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Shopper
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Viewer
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.OrdersFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.BasketView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.HeaderGoneView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.HeaderView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.SeatButton
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.SeatMapView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.SeatRow
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.ShowGoneView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.ShowPageView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.ShowSignals
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.TicketRow
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.template.TemplateRenderer

fun ShowPage(workspace: Workspace, boxOffice: BoxOfficeFeature, orders: OrdersFeature, renderer: TemplateRenderer): Page {
    val header = Region("header", renderer, showId, boxOffice.header, fallback = HeaderGoneView) { header, _ ->
        if (header == null) return@Region HeaderGoneView
        HeaderView(header.title, header.seatsLeft, header.watching.map { Viewer(it).name }.sorted())
    }
    // region seats
    val seats = Region("seats", renderer, showId, boxOffice.seatMap, fallback = ShowGoneView) { map, _ ->
        if (map == null) return@Region ShowGoneView
        SeatMapView(map.show.id, map.seats.groupBy { it.seat.row }.map { (row, seats) ->
            SeatRow(row, seats.map { SeatButton(it.seat, it.seat.number, it.reservedBy?.toString().orEmpty()) })
        })
    }
    // endregion seats
    // region basket
    val basket = Region("basket", renderer, { request -> Shopper(showId(request), principal(request).id) }, orders.basket) { basket, shopper ->
        BasketView(shopper.show, basket.reserved, basket.tickets.map { TicketRow(it.seats.joinToString(" "), it.status) })
    }
    // endregion basket

    // region page
    return Page(
        workspace,
        Layout(listOf(header, seats, basket), renderer, subject = seats, signals = ShowSignals()) { shell, (_, show, fan) -> ShowPageView(shell, show, fan.id) },
        Viewing(asFan, showId, boxOffice.fan, onConnect = boxOffice.watch),
    )
    // endregion page
}
