package content.ecosystem.aether.reference.fanbelt.guide

import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.routes

// region routes
val showRoutes = routes("/shows/{show}" bind GET to { request: Request -> Response(OK).body("…") })
// endregion routes
