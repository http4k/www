package content.ecosystem.aether.reference.fanbelt.jobs

import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.routing.bind
import org.http4k.routing.poly

// region worker
fun Worker(runtime: AppRuntime = AppRuntime(), infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val orders = OrdersFeature(runtime.http, runtime.random)

    return Node(poly("/health" bind GET to { Response(OK) }), infra, orders.charge)
}
// endregion worker
