// fold
package content.tutorial.building_with_fanbelt.part1

// unfold
import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.regex
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke

// region seat
class SeatRef private constructor(value: String) : StringValue(value) {
    val row get() = value.first()
    val number get() = value.drop(1).toInt()

    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-E][1-8]".regex)
}

val allSeats = ('A'..'E').flatMap { row -> (1..8).map { SeatRef.of("$row$it") } }
// endregion seat

// region booking
data class Booking(override val id: SeatRef) : Identified<SeatRef>
// endregion booking

// region domain
class BoxOffice(tables: Tables) {
    private val bookings = tables<SeatRef, Booking>(TableName.of("bookings"))

    fun taken() = bookings.page().items.map { it.id }.toSet()

    fun reserve(seat: SeatRef) {
        if (bookings.get(seat) == null) bookings.insert(Booking(seat))
    }
}
// endregion domain
