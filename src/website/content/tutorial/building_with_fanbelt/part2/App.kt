// fold
package content.tutorial.building_with_fanbelt.part2

// unfold
import org.http4k.core.Method.POST
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.lens.Path
import org.http4k.lens.value
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.server.Jetty
import org.http4k.template.HandlebarsTemplates

val seat = Path.value(SeatRef).of("seat")

// region app
fun App(infra: AppInfra): Node {
    val workspace = Workspace(infra, "/theatres/{theatre}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    val theatre = poly(
        listOf(
            routes(
                "/seats/{seat}/reserve" bind POST to workspace.execute(BoxOfficeFeature.reserve, ::fan, input = seat),
                "/seats/{seat}/release" bind POST to workspace.execute(BoxOfficeFeature.release, ::fan, input = seat),
            )
        ),
        "/" bind ShowPage(workspace, renderer),
    )
    return Node(EnsureFan.then(workspace.routes(theatre)), infra)
}
// endregion app

fun main() {
    val infra = AppInfra(AppRuntime())
    App(infra).asServer(Jetty(9000)).start()
    PlainTenancy.create(infra, TenantId.of("demo"))
    println("Open http://localhost:9000/theatres/demo/ in two browsers")
}
