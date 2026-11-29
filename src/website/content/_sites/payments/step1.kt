package content._sites.payments

import org.http4k.connect.x402.Http
import org.http4k.connect.x402.X402Facilitator
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.filter.ServerFilters
import org.http4k.filter.X402PaymentRequired

val facilitator = X402Facilitator.Http(Uri.of("https://x402.example.com"))

val premium = ServerFilters.X402PaymentRequired(facilitator) { listOf(price) }
    .then { Response(OK).body("premium content") }
