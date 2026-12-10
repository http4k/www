// fold
package content.tutorial.building_with_fanbelt.part6

// unfold
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.template.HandlebarsTemplates

// region app
fun App(infra: AppInfra): Node {
    val workspace = Workspace(infra, "/theatres/{theatre}")
    val renderer = HandlebarsTemplates().CachingClasspath()
    val showSeat = { request: Request -> ShowSeat(showId(request), seat(request)) }

    val theatre = poly(
        listOf(
            routes(
                "/shows/{show}/seats/{seat}/reserve" bind POST to workspace.execute(BoxOfficeFeature.reserve, ::fan, input = showSeat),
                "/shows/{show}/seats/{seat}/release" bind POST to workspace.execute(BoxOfficeFeature.release, ::fan, input = showSeat),
            )
        ),
        "/shows/{show}" bind ShowPage(workspace, renderer),
        "/" bind TheatrePage(workspace, renderer),
    )
    return Node(EnsureFan.then(workspace.routes(theatre)), infra)
}
// endregion app

// region main
fun main() {
    val infra = AppInfra(AppRuntime())
    App(infra).asServer(Jetty(9000)).start()
    Theatres.open(infra, TenantId.of("demo"), listOf("Midnight Owls", "The Lantern Choir"))
    Theatres.open(infra, TenantId.of("palace"), listOf("Hamlet"))
    println("Open http://localhost:9000/theatres/demo/ in two browsers")
}
// endregion main
