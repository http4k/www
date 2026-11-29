package content._sites.payments

import org.http4k.client.JavaHttpClient
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.then
import org.http4k.filter.ClientFilters
import org.http4k.filter.X402PaymentRequired

val client = ClientFilters.X402PaymentRequired(wallet)
    .then(JavaHttpClient())

val content = client(Request(GET, "https://api.example.com/premium"))
