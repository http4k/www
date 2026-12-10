// fold
package content.tutorial.building_with_fanbelt.part7

// unfold
import org.http4k.fanbelt.testing.TestTenant
import java.util.UUID

// region domainDriver
class DomainBoxOfficeDriver : BoxOfficeDriver {
    private val tenant = TestTenant().apply { given(Theatres.open, Unit, listOf("Midnight Owls")) }

    override fun fan(name: String): Fan = DomainFan(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray())))

    private inner class DomainFan(private val id: FanId) : Fan {
        override fun watches(show: ShowId) {
            tenant.open(BoxOfficeFeature.watch, id, show)
            seesTaken(show)
        }

        override fun reserves(show: ShowId, seat: SeatRef) = tenant.execute(BoxOfficeFeature.reserve, id, ShowSeat(show, seat))

        override fun seesTaken(show: ShowId) = tenant.read(BoxOfficeFeature.bookings, show).map { it.id.seat }.toSet()
    }
}
// endregion domainDriver

// region domainTest
class BoxOfficeDomainTest : BoxOfficeContract {
    override val driver = DomainBoxOfficeDriver()
}
// endregion domainTest
