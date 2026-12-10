// fold
package content.tutorial.building_with_fanbelt.part3

// unfold
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.state.topic

// region feature
object BoxOfficeFeature : Feature<BoxOffice, FanId>(::BoxOffice) {
    val bookings by state { boxOffice -> boxOffice.bookings() }

    // region watching
    val watching by presence(FanId)

    val watch by visit { scope, fan -> scope.join(watching, fan) }
    // endregion watching

    // region rule
    val yourBooking by rule { ctx, fan, seat: SeatRef ->
        val booking = ctx.domain.booking(seat)
        when {
            booking == null -> Rejected(seatField, "You have no reservation of $seat")
            booking.fan != fan -> Denied
            else -> Allowed(booking)
        }
    }
    // endregion rule

    // region reserve
    val reserve by operation { boxOffice, fan, seat: SeatRef ->
        val booking = boxOffice.booking(seat)
        when {
            booking == null -> {
                boxOffice.reserve(seat, fan)
                Changes.of(bookings.topic())
            }
            booking.fan == fan -> Changes.none()
            else -> Rejected(seatField, "Someone just took $seat")
        }
    }
    // endregion reserve

    // region release
    val release by operation(yourBooking) { boxOffice, _, _: SeatRef, booking ->
        boxOffice.release(booking)
        Changes.of(bookings.topic())
    }
    // endregion release
}
// endregion feature
