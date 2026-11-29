package content._sites.payments

import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.security.X402Security

val security = X402Security({ listOf(price) }, facilitator)

val api = routes(
    "/free" bind GET to { Response(OK).body("free content") },
    "/premium" bind security.filter.then { Response(OK).body("paid content") }
)
