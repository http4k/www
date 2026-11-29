package content._sites.webauthn

import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.routing.bind
import org.http4k.routing.routes

val app = routes(
    "/passkeys" bind passkeys.routes,
    "/account" bind GET to passkeys.authFilter
        .then { Response(OK).body("members only") },
    "/logout" bind GET to passkeys.logout,
    "/" bind GET to { Response(OK).body("public home") }
)
