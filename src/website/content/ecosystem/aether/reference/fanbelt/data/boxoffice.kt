package content.ecosystem.aether.reference.fanbelt.data

import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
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
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.withFanbeltMappings
import org.http4k.format.ConfigurableMoshi
import org.http4k.format.standardConfig
import org.http4k.format.value
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Random
import java.util.UUID

// region values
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
// endregion values

// region rows
data class Show(override val id: ShowId, val title: ShowTitle, val rows: Int, val seatsPerRow: Int) : Identified<ShowId>

data class Booking(override val id: ShowSeat, val fan: FanId, val expiresAt: Instant, val show: ShowId = id.show) : Identified<ShowSeat> {
    fun holdsSeatAt(now: Instant) = now < expiresAt
}
// endregion rows

// region tables
class BoxOfficeTables(tables: Tables) {
    val shows = tables<ShowId, Show>(TableName.of("shows"))
    val bookings = tables<ShowSeat, Booking>(TableName.of("bookings"))
}
// endregion tables

// region json
object BoxOfficeJson : ConfigurableMoshi(
    standardConfig(KotlinJsonAdapterFactory())
        .withFanbeltMappings()
        .value(FanId)
        .value(ShowId)
        .value(ShowTitle)
        .value(ShowSeat)
        .done()
)
// endregion json

// region domain
class BoxOffice(private val tables: BoxOfficeTables, private val clock: Clock, private val random: Random) {
    fun shows() = tables.shows.page().items

    fun show(id: ShowId) = tables.shows.get(id)

    fun schedule(title: ShowTitle, rows: Int, seatsPerRow: Int) = ShowId.random(random).also { tables.shows.insert(Show(it, title, rows, seatsPerRow)) }

    fun bookings(show: ShowId) = tables.bookings.page(Booking::show eq show).items.filter { it.holdsSeatAt(clock.instant()) }

    fun reserve(pick: ShowSeat, fan: FanId) {
        val booking = Booking(pick, fan, clock.instant() + Duration.ofMinutes(5))
        if (tables.bookings.get(pick) == null) tables.bookings.insert(booking) else tables.bookings.update(pick) { booking }
    }
}
// endregion domain
