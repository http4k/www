package content.ecosystem.aether.reference.fanbelt.running

import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import content.ecosystem.aether.reference.fanbelt.jobs.Actor
import content.ecosystem.aether.reference.fanbelt.jobs.FanId
import content.ecosystem.aether.reference.fanbelt.jobs.OrderId
import content.ecosystem.aether.reference.fanbelt.jobs.OrdersFeature
import org.http4k.config.Environment.Companion.ENV
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.cookie.cookie
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.store.exposed.ExposedBackend
import org.http4k.fanbelt.store.postgres.PostgresDatabase
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.withFanbeltMappings
import org.http4k.format.ConfigurableMoshi
import org.http4k.format.standardConfig
import org.http4k.format.value
import org.http4k.lens.Query
import org.http4k.lens.int
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.server.Jetty

object OrdersJson : ConfigurableMoshi(
    standardConfig(KotlinJsonAdapterFactory())
        .withFanbeltMappings()
        .value(FanId)
        .value(OrderId)
        .done()
)

val asFan = { request: Request -> Actor.Fan(FanId.parse(request.cookie("fan")!!.value)) }

val seats = Query.int().required("seats")

// region app
fun App(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val orders = OrdersFeature(runtime.http, runtime.random)
    val workspace = Workspace(infra, "/theatres/{theatre}")

    val theatre = poly(listOf(routes("/orders" bind POST to workspace.execute(orders.checkout, asFan) { seats(it) })))

    return Node(workspace.routes(theatre), infra, orders.charge)
}
// endregion app

// region main
fun main() {
    val dataSource = HikariDataSource(HikariConfig().apply { jdbcUrl = "jdbc:postgresql://localhost:5432/boxoffice" })

    App { runtime ->
        AppInfra(runtime, env = ENV) { ExposedBackend(dataSource, PostgresDatabase(), runtime.events).storage(OrdersJson) }
    }.asServer(Jetty(9000)).start()
}
// endregion main
