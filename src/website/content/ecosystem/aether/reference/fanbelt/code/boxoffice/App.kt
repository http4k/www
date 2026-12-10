package content.ecosystem.aether.reference.fanbelt.code.boxoffice

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.OrdersFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.web.BoxOfficeRoutes
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.web.EnsureViewer
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.web.ShowPage
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.web.TheatrePage
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.web.identified
import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.SEE_OTHER
import org.http4k.core.then
import org.http4k.fanbelt.events.ReportFailures
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.filter.PolyFilters
import org.http4k.lens.location
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.template.HandlebarsTemplates

// region app
fun App(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val boxOffice = BoxOfficeFeature(runtime.clock, runtime.random)
    val orders = OrdersFeature(boxOffice, runtime)
    val workspace = Workspace(infra, "/theatres/{theatre}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    // region mount
    val oneTheatre = poly(
        listOf(BoxOfficeRoutes(boxOffice, orders, workspace)),
        "/shows/{show}" bind ShowPage(workspace, boxOffice, orders, renderer),
        "/" bind TheatrePage(workspace, boxOffice, renderer),
    )

    // fold http4k filters around workspace.routes(identified.then(oneTheatre))
    val home = poly(EnsureViewer(runtime.random).then("/" bind GET to { Response(SEE_OTHER).location(workspace.uri(TenantId.of("demo"))) }))

    val app = PolyFilters.ReportTransaction(runtime.events)
        .then(ReportFailures(runtime.events))
        .then(poly(home, workspace.routes(identified.then(oneTheatre))))
    // endregion mount
    // unfold

    return Node(app, infra, orders.charge)
}
// endregion app
