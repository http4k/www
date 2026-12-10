package content.ecosystem.aether.reference.fanbelt.code.boxoffice.web

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowSeat
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.OrdersFeature
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.routing.RoutingHttpHandler
import org.http4k.routing.bind
import org.http4k.routing.routes

// region routes
val asFan = { request: Request -> Actor.Fan(principal(request).id) }

fun BoxOfficeRoutes(boxOffice: BoxOfficeFeature, orders: OrdersFeature, workspace: Workspace): RoutingHttpHandler =
    routes(
        "/shows/{show}/seats/{seat}/reserve" bind POST to workspace.execute(boxOffice.reserve, asFan) { ShowSeat(showId(it), seat(it)) },
        "/shows/{show}/seats/{seat}/release" bind POST to workspace.execute(boxOffice.release, asFan) { ShowSeat(showId(it), seat(it)) },
        "/shows/{show}/checkout" bind POST to workspace.execute(orders.checkout, asFan, input = showId),
    )
// endregion routes
