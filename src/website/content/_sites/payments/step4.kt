package content._sites.payments

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.connect.x402.FakeX402Facilitator
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Status.Companion.PAYMENT_REQUIRED
import org.http4k.core.then
import org.http4k.filter.ClientFilters
import org.http4k.filter.ServerFilters
import org.http4k.filter.X402PaymentRequired
import org.junit.jupiter.api.Test

class PremiumContentTest {
    private val app = ServerFilters
        .X402PaymentRequired(FakeX402Facilitator().client()) { listOf(price) }
        .then { Response(OK).body("premium content") }

    @Test
    fun `asks for payment`() {
        val response = app(Request(GET, "/premium"))
        assertThat(response.status, equalTo(PAYMENT_REQUIRED))
    }

    @Test
    fun `serves paying clients`() {
        val client = ClientFilters.X402PaymentRequired(wallet).then(app)
        assertThat(client(Request(GET, "/premium")).status, equalTo(OK))
    }
}
