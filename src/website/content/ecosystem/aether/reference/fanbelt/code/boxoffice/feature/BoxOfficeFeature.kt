package content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Header
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.SeatMap
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.SeatView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowSeat
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ViewerId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.seatField
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.store.BoxOfficeTables
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.feature.flatMap
import java.time.Clock
import java.util.Random

// region feature
class BoxOfficeFeature(clock: Clock, random: Random) : Feature<BoxOffice, Actor>({ tables -> BoxOffice(BoxOfficeTables(tables), clock, random) }) {
    // fold states, rules and operations: steps 5 to 9
    // region states
    val shows by state { boxOffice -> boxOffice.shows() }
    val bookings by state(ShowId) { boxOffice, id -> boxOffice.bookings(id) }
    // endregion states
    // region presence
    val watching by presence(ViewerId, ShowId)
    // endregion presence

    // region seatMap
    val seatMap by derived { ctx, id: ShowId ->
        val held = ctx.domain.stillHeld(ctx.read(bookings, id))
        held.filter { it.order == null }.forEach { ctx.stale(at = it.expiresAt) }
        val holders = held.associate { it.id.seat to it.fan }
        val show = ctx.domain.show(id)
        if (show == null) null else SeatMap(show, show.layout.seats.map { seat -> SeatView(seat, holders[seat]) })
    }
    // endregion seatMap

    // region header
    val header by derived { ctx, id: ShowId ->
        val map = ctx.read(seatMap, id)
        if (map == null) null else Header(map.show.title, map.seats.count { it.reservedBy == null }, ctx.read(watching, id).keys)
    }
    // endregion header

    // region rules
    val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    val yourBooking by rule { ctx, actor, pick: ShowSeat ->
        ctx.read(fan, actor).flatMap { fan ->
            val booking = ctx.domain.booking(pick)
            when {
                booking == null -> Rejected(seatField, "You have no reservation of ${pick.seat}")
                booking.fan != fan.id -> Denied
                else -> Allowed(booking)
            }
        }
    }
    // endregion rules

    // region watch
    val watch by visit(fan) { scope, _, show: ShowId, fan -> scope.join(watching, fan.id, show) }
    // endregion watch

    // region reserve
    val reserve by operation(fan) { boxOffice, actor, pick: ShowSeat, fan ->
        val show = boxOffice.show(pick.show) ?: return@operation Rejected(seatField, "No such show")
        if (pick.seat !in show.layout) return@operation Rejected(seatField, "No such seat at this show")
        val reservedBy = boxOffice.booking(pick)?.fan
        if (reservedBy != null && reservedBy != fan.id) return@operation Rejected(seatField, "Someone just took ${pick.seat}")
        boxOffice.reserve(pick, fan.id)
        Changes.of(bookings.topic(pick.show))
    }
    // endregion reserve

    val release by operation(yourBooking) { boxOffice, actor, pick: ShowSeat, booking ->
        if (booking.order != null) return@operation Rejected(seatField, "${pick.seat} is already paid for")
        boxOffice.release(booking)
        Changes.of(bookings.topic(pick.show))
    }
    // unfold
}
// endregion feature
