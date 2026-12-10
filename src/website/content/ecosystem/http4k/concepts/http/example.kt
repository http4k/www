package content.ecosystem.http4k.concepts.http

import org.http4k.client.ApacheClient
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.RouterDescription
import org.http4k.routing.RoutingResult
import org.http4k.server.Jetty
import org.http4k.server.asServer

// region handler
typealias HttpHandler = (Request) -> Response
// endregion handler

fun serve(app: HttpHandler) {
    // region server
    val jettyServer = app.asServer(Jetty(9000)).start()
    // endregion server
}

// region client
val client: HttpHandler = ApacheClient()
// endregion client

fun MyApp1(): HttpHandler = { Response(OK) }

fun MyApp2(downstream: HttpHandler): HttpHandler = downstream

// region compose
val app1: HttpHandler = MyApp1()
val app2: HttpHandler = MyApp2(app1)
// endregion compose

// region filter
fun interface Filter : (HttpHandler) -> HttpHandler
// endregion filter

// region router
interface Router {
    val description: RouterDescription
    operator fun invoke(request: Request): RoutingResult
}
// endregion router
