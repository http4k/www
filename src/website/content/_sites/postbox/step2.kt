package content._sites.postbox

import org.http4k.core.HttpHandler
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.postbox.PostboxHandlers
import org.http4k.postbox.RequestIdResolvers.fromHeader

val transactor = postboxStorage()

val outbox = PostboxHandlers(transactor)

val sms: HttpHandler = outbox.intercepting(fromHeader("x-order-id"))

val accepted = sms(
    Request(POST, "https://sms.example.com/send")
        .header("x-order-id", "order-42")
        .body("Your order is on its way")
)
