package content._sites.postbox

import org.http4k.core.Method.GET
import org.http4k.postbox.RequestIdResolvers.fromPath
import org.http4k.routing.bind
import org.http4k.routing.routes

val smsStatus = routes(
    "/sms/{orderId}" bind GET to outbox.status(fromPath("orderId"))
)
