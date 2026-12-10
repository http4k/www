// fold
package content.tutorial.building_with_fanbelt.part3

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
import org.http4k.fanbelt.store.invoke
import java.util.UUID

class SeatRef private constructor(value: String) : StringValue(value) {
    val row get() = value.first()
    val number get() = value.drop(1).toInt()

    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-E][1-8]".regex)
}

val allSeats = ('A'..'E').flatMap { row -> (1..8).map { SeatRef.of("$row$it") } }

// region fan
class FanId private constructor(value: UUID) : UUIDValue(value) {
    val name get() = names[(value.leastSignificantBits and 0xff).toInt() % names.size]

    companion object : UUIDValueFactory<FanId>(::FanId)
}

private val names = listOf("Otter", "Badger", "Heron", "Lynx", "Panda", "Fox", "Owl", "Hare", "Seal", "Wren")
// endregion fan

// region booking
data class Booking(override val id: SeatRef, val fan: FanId) : Identified<SeatRef>

val seatField = FieldName.of("seat")
// endregion booking

// region domain
class BoxOffice(tables: Tables) {
    private val bookings = tables<SeatRef, Booking>(TableName.of("bookings"))

    fun bookings() = bookings.page().items

    fun booking(seat: SeatRef) = bookings.get(seat)

    fun reserve(seat: SeatRef, fan: FanId) = bookings.insert(Booking(seat, fan))

    fun release(booking: Booking) = bookings.delete(booking.id)
}
// endregion domain
