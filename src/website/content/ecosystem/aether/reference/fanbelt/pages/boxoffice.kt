package content.ecosystem.aether.reference.fanbelt.pages

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.regex
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Hidden
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.flatMap
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import java.util.UUID

class FanId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<FanId>(::FanId)
}

class ShowId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ShowId>(::ShowId)
}

class SeatRef private constructor(value: String) : StringValue(value) {
    val row get() = value.first()
    val number get() = value.drop(1).toInt()

    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-Z][0-9]{1,2}".regex)
}

class ShowSeat private constructor(value: String) : StringValue(value) {
    val show get() = ShowId.parse(value.substringBefore(':'))
    val seat get() = SeatRef.of(value.substringAfter(':'))

    companion object : StringValueFactory<ShowSeat>(::ShowSeat, "[0-9a-f-]{36}:[A-Z][0-9]{1,2}".regex)
}

fun ShowSeat(show: ShowId, seat: SeatRef) = ShowSeat.of("$show:$seat")

sealed interface Actor {
    data class Fan(val id: FanId) : Actor
    data object System : Actor
}

data class Show(override val id: ShowId, val title: String, val seats: List<SeatRef>) : Identified<ShowId>

data class Booking(override val id: ShowSeat, val fan: FanId, val show: ShowId = id.show) : Identified<ShowSeat>

data class Pick(val show: ShowId, val seat: String)

data class SeatView(val seat: SeatRef, val reservedBy: FanId?)

data class SeatMap(val show: Show, val seats: List<SeatView>)

private val seatField = FieldName.of("seat")

class BoxOffice(tables: Tables) {
    private val shows = tables<ShowId, Show>(TableName.of("shows"))
    private val bookings = tables<ShowSeat, Booking>(TableName.of("bookings"))

    fun shows() = shows.page().items

    fun show(id: ShowId) = shows.get(id)

    fun bookings(show: ShowId) = bookings.page(Booking::show eq show).items

    fun reserve(pick: ShowSeat, fan: FanId) = bookings.insert(Booking(pick, fan))

    fun releaseAll(show: ShowId, fan: FanId) = bookings.delete((Booking::show eq show) and (Booking::fan eq fan))
}

class BoxOfficeFeature : Feature<BoxOffice, Actor>({ tables -> BoxOffice(tables) }) {
    val shows by state { it.shows() }
    val bookings by state(ShowId) { boxOffice, show -> boxOffice.bookings(show) }
    val watching by presence(FanId, ShowId)

    val seatMap by derived { ctx, id: ShowId ->
        val holders = ctx.read(bookings, id).associate { it.id.seat to it.fan }
        ctx.domain.show(id)?.let { show -> SeatMap(show, show.seats.map { SeatView(it, holders[it]) }) }
    }

    val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    // region seatingPlan
    val seatingPlan by rule { ctx, actor, show: ShowId ->
        ctx.read(fan, actor).flatMap { ctx.read(seatMap, show)?.let(::Allowed) ?: Hidden }
    }
    // endregion seatingPlan

    // region watch
    val watch by visit(fan) { scope, _, show: ShowId, fan -> scope.join(watching, fan.id, show) }
    // endregion watch

    val reserve by operation(fan) { boxOffice, _, pick: Pick, fan ->
        val seat = seatField.check(SeatRef, pick.seat, "Pick a seat such as F12").orElse { return@operation it }
        val show = boxOffice.show(pick.show) ?: return@operation Rejected(seatField, "No such show")
        if (seat !in show.seats) return@operation Rejected(seatField, "No such seat at this show")
        if (boxOffice.bookings(pick.show).any { it.id.seat == seat }) return@operation Rejected(seatField, "Someone just took $seat")
        boxOffice.reserve(ShowSeat(pick.show, seat), fan.id)
        Changes.of(bookings.topic(pick.show))
    }

    val releaseAll by operation(fan) { boxOffice, _, show: ShowId, fan ->
        boxOffice.releaseAll(show, fan.id)
        Changes.of(bookings.topic(show))
    }
}
