// fold
package content.tutorial.building_with_fanbelt.part7

// unfold
import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.eventually
import org.junit.jupiter.api.Test

// region driver
interface BoxOfficeDriver {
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
        val ann = driver.fan("ann")
        val bob = driver.fan("bob")
        bob.watches(OWLS)

        assertThat(ann.reserves(OWLS, C4), equalTo(Verdict.Accepted))

        eventually { assertThat(bob.seesTaken(OWLS), equalTo(setOf(C4))) }
    }

    companion object {
        val OWLS = ShowId.of("midnight-owls")
        val C4 = SeatRef.of("C4")
    }
}
// endregion contract
