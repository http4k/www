package content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Booking
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Opening
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.RESERVED_FOR
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Show
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowSeat
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ViewerId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.store.BoxOfficeTables
import dev.forkhandles.values.random
import org.http4k.fanbelt.store.eq
import java.time.Clock
import java.util.Random

// region domain
class BoxOffice(private val tables: BoxOfficeTables, private val clock: Clock, private val random: Random) {
    fun open(opening: Opening) {
        opening.shows.forEach { (title, layout) -> tables.shows.insert(Show(ShowId.random(random), title, layout)) }
    }

    fun shows() = tables.shows.page().items

    fun show(id: ShowId) = tables.shows.get(id)

    // region page
    fun bookings(show: ShowId) = tables.bookings.page(Booking::show eq show).items
    // endregion page

    fun stillHeld(bookings: List<Booking>) = bookings.filter { it.holdsSeatAt(clock.instant()) }

    fun booking(pick: ShowSeat) = tables.bookings.get(pick)?.takeIf { it.holdsSeatAt(clock.instant()) }

    fun reserve(pick: ShowSeat, fan: ViewerId) {
        val booking = Booking(pick, fan, clock.instant() + RESERVED_FOR)
        if (tables.bookings.get(booking.id) == null) tables.bookings.insert(booking) else tables.bookings.update(booking.id) { booking }
    }

    fun release(booking: Booking) = tables.bookings.delete(booking.id)
}
// endregion domain
