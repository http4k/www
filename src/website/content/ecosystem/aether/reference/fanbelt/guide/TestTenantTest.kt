package content.ecosystem.aether.reference.fanbelt.guide

import boxoffice.domain.Actor
import boxoffice.domain.Layout
import boxoffice.domain.Opening
import boxoffice.domain.SeatRef
import boxoffice.domain.ShowSeat
import boxoffice.domain.ShowTitle
import boxoffice.feature.BoxOfficeFeature
import boxoffice.feature.Theatres
import boxoffice.viewerNamed
import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.TestTenant
import org.junit.jupiter.api.Test
import java.time.Duration

class TestTenantTest {
    private val ann = viewerNamed("ann")
    private val bob = viewerNamed("bob")
    private val a1 = SeatRef.of("A1")
    private val f12 = SeatRef.of("F12")
    private val opening = Opening(mapOf(ShowTitle.of("Midnight Owls") to Layout(rows = 8, seatsPerRow = 12)))

    @Test
    fun `a test tenant drives the box office with no HTTP`() {
        // region tenant
        val tenant = TestTenant()
        val boxOffice = BoxOfficeFeature(tenant.runtime.clock, tenant.runtime.random)

        with(tenant) {
            given(Theatres(boxOffice).open, Actor.System, opening)           // the theatre exists from here
            val show = read(boxOffice.shows).single().id
            given(boxOffice.reserve, Actor.Fan(bob), ShowSeat(show, a1))      // setup: must be accepted, returns its result
            join(boxOffice.watching, bob, show)                               // Bob opens the page
            execute(boxOffice.reserve, Actor.Fan(ann), ShowSeat(show, f12))   // Accepted, Rejected(reasons), Denied or Hidden
            read(boxOffice.seatMap, show)                                     // read as a page watching it would
            tick(Duration.ofMinutes(5))                                       // the clock moves; the reservations lapse
            // fold
            assertThat(read(boxOffice.seatMap, show)!!.seats.mapNotNull { it.reservedBy }, equalTo(emptyList()))
            // unfold
        }
        // endregion tenant
    }
}
