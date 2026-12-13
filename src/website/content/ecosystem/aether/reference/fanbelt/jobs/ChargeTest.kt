package content.ecosystem.aether.reference.fanbelt.jobs

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.core.HttpHandler
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Status.Companion.SERVICE_UNAVAILABLE
import org.http4k.events.MetadataEvent
import org.http4k.fanbelt.job.JobFailed
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.testing.RecordingEvents
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID

// region test
class FakePaymentProvider : HttpHandler {
    var up = true

    override fun invoke(request: Request) = if (up) Response(OK) else Response(SERVICE_UNAVAILABLE)
}

class ChargeTest {
    private val payments = FakePaymentProvider()
    private val events = RecordingEvents()
    private val runtime = TestRuntime(events = events, http = payments)
    private val tenant = TestTenant(runtime)
    private val orders = OrdersFeature(runtime.http, runtime.random)
    private val ann = Actor.Fan(FanId.of(UUID.randomUUID()))

    @Test
    fun `a charge that fails runs again until the provider answers`() = with(tenant) {
        given(PlainTenancy.create)
        runs(orders.charge)
        payments.up = false

        given(orders.checkout, ann, 2)
        val placed = tables { it<OrderId, Order>(TableName.of("orders")).page().items.single() }.id

        assertThat(read(orders.order, placed)?.status, equalTo(OrderStatus.Pending))
        assertThat(failedKeys(), equalTo(listOf(placed.toString())))

        payments.up = true
        tick(Duration.ofSeconds(1))

        assertThat(read(orders.order, placed)?.status, equalTo(OrderStatus.Confirmed))
    }

    private fun failedKeys() = events.filterIsInstance<MetadataEvent>().map { it.event }.filterIsInstance<JobFailed>().map { it.key.toString() }
}
// endregion test
