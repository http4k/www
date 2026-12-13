package content.ecosystem.aether.reference.fanbelt.testing

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.startsWith
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.testing.TestTenant
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Random
import java.util.UUID

class ForgetfulBoxOfficeFeature(random: Random) : Feature<BoxOffice, Actor>({ tables -> BoxOffice(tables, random) }) {
    val bookings by state(ShowId) { boxOffice, show -> boxOffice.bookings(show) }

    private val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    // region forgets
    val reserve by operation(fan) { boxOffice, _, pick: ShowSeat, fan ->
        boxOffice.reserve(pick, fan.id)
        Changes.none()
    }
    // endregion forgets
}

// region test
class MissedPublishTest {
    private val tenant = TestTenant()
    private val boxOffice = ForgetfulBoxOfficeFeature(tenant.runtime.random)

    @Test
    fun `a reservation that publishes nothing fails the step`() = with(tenant) {
        given(PlainTenancy.create)
        val show = ShowId.of(UUID.randomUUID())
        read(boxOffice.bookings, show)

        val missed = assertThrows<IllegalStateException> {
            execute(boxOffice.reserve, fanNamed("ann"), ShowSeat(show, SeatRef.of("A1")))
        }

        assertThat(missed.message.orEmpty(), startsWith("bookings($show) changed without being published"))
    }
}
// endregion test
