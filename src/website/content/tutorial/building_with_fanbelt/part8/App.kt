// fold
package content.tutorial.building_with_fanbelt.part8

// unfold
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.http4k.config.Environment.Companion.ENV
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.then
import org.http4k.fanbelt.bus.postgres.PostgresTransport
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.store.exposed.ExposedBackend
import org.http4k.fanbelt.store.postgres.PostgresDatabase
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

// region infra
fun PostgresInfra(jdbcUrl: String): AppInfra {
    val dataSource = HikariDataSource(HikariConfig().apply { this.jdbcUrl = jdbcUrl })
    val runtime = AppRuntime()
    val backend = ExposedBackend(dataSource, PostgresDatabase(), runtime.events)
    return AppInfra(runtime, PostgresTransport(dataSource), backend.presence(), ENV) { backend.storage(BoxOfficeJson) }
}
// endregion infra

// region main
fun main() {
    val database = "jdbc:postgresql://localhost:5432/boxoffice?user=postgres"
    HikariDataSource(HikariConfig().apply { jdbcUrl = database }).use(::migrate)

    val first = PostgresInfra(database)
    App(first).asServer(Jetty(9000)).start()
    App(PostgresInfra(database)).asServer(Jetty(9001)).start()

    Theatres.open(first, TenantId.of("demo"), listOf("Midnight Owls", "The Lantern Choir"))
    Theatres.open(first, TenantId.of("palace"), listOf("Hamlet"))
    println("Open http://localhost:9000/theatres/demo/ in one browser, and http://localhost:9001/theatres/demo/ in another")
}
// endregion main
