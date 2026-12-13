package content.ecosystem.aether.reference.fanbelt.testing

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.eventually
import org.junit.jupiter.api.Test
import java.util.UUID

// region driver
interface BoxOfficeDriver {
    fun show(title: String): ShowId
    fun fan(name: String): Fan
}

interface Fan {
    fun watches(show: ShowId)
    fun reserves(show: ShowId, seat: SeatRef): Verdict
    fun seesTaken(show: ShowId): Set<SeatRef>
}
// endregion driver

// region contract
interface BoxOfficeContract {
    val driver: BoxOfficeDriver

    @Test
    fun `a seat one fan reserves shows as taken for everyone watching`() {
        val show = driver.show("Midnight Owls")
        val ann = driver.fan("ann")
        val bob = driver.fan("bob")
        bob.watches(show)

        assertThat(ann.reserves(show, A1), equalTo(Verdict.Accepted))

        eventually { assertThat(bob.seesTaken(show), equalTo(setOf(A1))) }
    }

    @Test
    fun `a seat that is taken can't be reserved again`() {
        val show = driver.show("Midnight Owls")
        driver.fan("ann").reserves(show, A1)

        assertThat(driver.fan("bob").reserves(show, A1), equalTo(Verdict.Rejected("Someone just took A1")))
    }

    companion object {
        val A1 = SeatRef.of("A1")
    }
}
// endregion contract

fun fanNamed(name: String) = Actor.Fan(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray())))

// region domainDriver
class DomainBoxOfficeDriver : BoxOfficeDriver {
    private val tenant = TestTenant()
    private val boxOffice = BoxOfficeFeature(tenant.runtime.random)

    init {
        tenant.given(Theatres(boxOffice).open, Actor.System, Opening(listOf("Midnight Owls")))
    }

    override fun show(title: String) = tenant.read(boxOffice.shows).single { it.title == title }.id

    override fun fan(name: String): Fan = DomainFan(fanNamed(name))

    private inner class DomainFan(private val actor: Actor.Fan) : Fan {
        override fun watches(show: ShowId) {
            tenant.open(boxOffice.watch, actor, show)
            seesTaken(show)
        }

        override fun reserves(show: ShowId, seat: SeatRef) = tenant.execute(boxOffice.reserve, actor, ShowSeat(show, seat))

        override fun seesTaken(show: ShowId) = tenant.read(boxOffice.bookings, show).map { it.id.seat }.toSet()
    }
}

class BoxOfficeDomainTest : BoxOfficeContract {
    override val driver = DomainBoxOfficeDriver()
}
// endregion domainDriver
