// fold
package content.tutorial.building_with_fanbelt.part4

// unfold
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.tenancy.Tenancy

// region feature
object BoxOfficeFeature : Feature<BoxOffice, FanId>(::BoxOffice) {
    // region states
    val shows by state { boxOffice -> boxOffice.shows() }
    val bookings by state(ShowId) { boxOffice, show -> boxOffice.bookings(show) }
    // endregion states

    // region watching
    val watching by presence(FanId, ShowId)

    val watch by visit { scope, fan, show: ShowId -> scope.join(watching, fan, show) }
    // endregion watching

    val yourBooking by rule { ctx, fan, seat: ShowSeat ->
        val booking = ctx.domain.booking(seat)
        when {
            booking == null -> Rejected(seatField, "You have no reservation of ${seat.seat}")
            booking.fan != fan -> Denied
            else -> Allowed(booking)
        }
    }

    // region reserve
    val reserve by operation { boxOffice, fan, seat: ShowSeat ->
        if (boxOffice.show(seat.show) == null) return@operation Rejected(seatField, "No such show")
        val booking = boxOffice.booking(seat)
        when {
            booking == null -> {
                boxOffice.reserve(seat, fan)
                Changes.of(bookings.topic(seat.show))
            }
            booking.fan == fan -> Changes.none()
            else -> Rejected(seatField, "Someone just took ${seat.seat}")
        }
    }
    // endregion reserve

    val release by operation(yourBooking) { boxOffice, _, seat: ShowSeat, booking ->
        boxOffice.release(booking)
        Changes.of(bookings.topic(seat.show))
    }
}
// endregion feature

// region theatres
object Theatres : Tenancy<BoxOffice, Unit>(::BoxOffice) {
    val open by creating { boxOffice, _, shows: List<String> ->
        shows.forEach(boxOffice::addShow)
        Changes.none()
    }
}
// endregion theatres
