// fold
package content.tutorial.building_with_fanbelt.part4

// unfold
import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.regex
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import java.util.UUID

class SeatRef private constructor(value: String) : StringValue(value) {
    val row get() = value.first()
    val number get() = value.drop(1).toInt()

    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-E][1-8]".regex)
}

val allSeats = ('A'..'E').flatMap { row -> (1..8).map { SeatRef.of("$row$it") } }

class FanId private constructor(value: UUID) : UUIDValue(value) {
    val name get() = names[(value.leastSignificantBits and 0xff).toInt() % names.size]

    companion object : UUIDValueFactory<FanId>(::FanId)
}

private val names = listOf("Otter", "Badger", "Heron", "Lynx", "Panda", "Fox", "Owl", "Hare", "Seal", "Wren")

// region show
class ShowId private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<ShowId>(::ShowId, "[a-z0-9-]+".regex)
}

class ShowSeat private constructor(value: String) : StringValue(value) {
    val show get() = ShowId.of(value.substringBefore(':'))
    val seat get() = SeatRef.of(value.substringAfter(':'))

    companion object : StringValueFactory<ShowSeat>(::ShowSeat, "[a-z0-9-]+:[A-E][1-8]".regex)
}

fun ShowSeat(show: ShowId, seat: SeatRef) = ShowSeat.of("$show:$seat")

data class Show(override val id: ShowId, val title: String) : Identified<ShowId>
// endregion show

// region booking
data class Booking(override val id: ShowSeat, val fan: FanId, val show: ShowId = id.show) : Identified<ShowSeat>
// endregion booking

val seatField = FieldName.of("seat")

// region domain
class BoxOffice(tables: Tables) {
    private val shows = tables<ShowId, Show>(TableName.of("shows"))
    private val bookings = tables<ShowSeat, Booking>(TableName.of("bookings"))

    fun addShow(title: String) = shows.insert(Show(ShowId.of(title.lowercase().replace(' ', '-')), title))

    fun shows() = shows.page().items

    fun show(id: ShowId) = shows.get(id)

    fun bookings(show: ShowId) = bookings.page(Booking::show eq show).items

    fun booking(seat: ShowSeat) = bookings.get(seat)

    fun reserve(seat: ShowSeat, fan: FanId) = bookings.insert(Booking(seat, fan))

    fun release(booking: Booking) = bookings.delete(booking.id)
}
// endregion domain
