package content.ecosystem.aether.reference.fanbelt.features

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.and
import dev.forkhandles.values.length
import dev.forkhandles.values.notBlank
import dev.forkhandles.values.random
import dev.forkhandles.values.regex
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.flatMap
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.feature.zip
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Random
import java.util.UUID

class FanId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<FanId>(::FanId)
}

class ShowId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ShowId>(::ShowId)
}

class ShowTitle private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<ShowTitle, String>(::ShowTitle, (1..80).length and notBlank(), String::trim)
}

class SeatRef private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-Z][0-9]{1,2}".regex)
}

class ShowSeat private constructor(value: String) : StringValue(value) {
    val show get() = ShowId.parse(value.substringBefore(':'))
    val seat get() = SeatRef.of(value.substringAfter(':'))

    companion object : StringValueFactory<ShowSeat>(::ShowSeat, "[0-9a-f-]{36}:[A-Z][0-9]{1,2}".regex)
}

fun ShowSeat(show: ShowId, seat: SeatRef) = ShowSeat.of("$show:$seat")

class OrderId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<OrderId>(::OrderId)
}

// region actor
sealed interface Actor {
    data class Fan(val id: FanId) : Actor
    data object System : Actor
}
// endregion actor

enum class Hall { Main, Studio }

data class Show(override val id: ShowId, val title: ShowTitle, val hall: Hall, val seats: List<SeatRef>) : Identified<ShowId>

data class Booking(override val id: ShowSeat, val fan: FanId, val expiresAt: Instant, val order: OrderId? = null, val show: ShowId = id.show) : Identified<ShowSeat>

data class NewShow(val title: String, val hall: String)

data class SeatView(val seat: SeatRef, val reservedBy: FanId?)

data class SeatMap(val show: Show, val seats: List<SeatView>)

val seatField = FieldName.of("seat")

class BoxOfficeTables(tables: Tables) {
    val shows = tables<ShowId, Show>(TableName.of("shows"))
    val bookings = tables<ShowSeat, Booking>(TableName.of("bookings"))
    val orders = tables<OrderId, Order>(TableName.of("orders"))
}

class BoxOffice(private val tables: BoxOfficeTables, private val clock: Clock, private val random: Random) {
    fun shows() = tables.shows.page().items

    fun show(id: ShowId) = tables.shows.get(id)

    fun schedule(title: ShowTitle, hall: Hall) = tables.shows.insert(Show(ShowId.random(random), title, hall, (1..20).map { SeatRef.of("A$it") }))

    fun bookings(show: ShowId) = tables.bookings.page(Booking::show eq show).items

    fun booking(pick: ShowSeat) = tables.bookings.get(pick)?.takeIf { it.order != null || clock.instant() < it.expiresAt }

    fun reserve(pick: ShowSeat, fan: FanId) {
        val booking = Booking(pick, fan, clock.instant() + Duration.ofMinutes(5))
        if (tables.bookings.get(pick) == null) tables.bookings.insert(booking) else tables.bookings.update(pick) { booking }
    }

    fun release(booking: Booking) = tables.bookings.delete(booking.id)
}

class BoxOfficeFeature(clock: Clock, random: Random) : Feature<BoxOffice, Actor>({ tables -> BoxOffice(BoxOfficeTables(tables), clock, random) }) {
    // region states
    val shows by state { boxOffice -> boxOffice.shows() }
    val bookings by state(ShowId) { boxOffice, id -> boxOffice.bookings(id) }

    val seatMap by derived { ctx, id: ShowId ->
        val holders = ctx.read(bookings, id).associate { it.id.seat to it.fan }
        ctx.domain.show(id)?.let { show -> SeatMap(show, show.seats.map { SeatView(it, holders[it]) }) }
    }
    // endregion states

    // region presence
    val watching by presence(FanId, ShowId)
    // endregion presence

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

    // region reserve
    val reserve by operation(fan) { boxOffice, _, pick: ShowSeat, fan ->
        val show = boxOffice.show(pick.show) ?: return@operation Rejected(seatField, "No such show")
        if (pick.seat !in show.seats) return@operation Rejected(seatField, "No such seat at this show")
        val reservedBy = boxOffice.booking(pick)?.fan
        if (reservedBy != null && reservedBy != fan.id) return@operation Rejected(seatField, "Someone just took ${pick.seat}")
        boxOffice.reserve(pick, fan.id)
        Changes.of(bookings.topic(pick.show))
    }
    // endregion reserve

    // region release
    val release by operation(yourBooking) { boxOffice, _, pick: ShowSeat, booking ->
        if (booking.order != null) return@operation Rejected(seatField, "${pick.seat} is already paid for")
        boxOffice.release(booking)
        Changes.of(bookings.topic(pick.show))
    }
    // endregion release

    // region watch
    val watch by visit(fan) { scope, _, show: ShowId, fan -> scope.join(watching, fan.id, show) }
    // endregion watch

    val schedule by operation { boxOffice, _, new: NewShow ->
        // region check
        val (title, hall) = FieldName.of("title").check(ShowTitle, new.title, "A title is 1 to 80 characters")
            .zip(FieldName.of("hall").check<Hall>(new.hall, "Pick the main hall or the studio")) { title, hall -> title to hall }
            .orElse { return@operation it }
        // endregion check
        boxOffice.schedule(title, hall)
        Changes.of(shows.topic())
    }
}
