package content.ecosystem.aether.reference.fanbelt.data

import org.http4k.fanbelt.store.Order.Newest
import org.http4k.fanbelt.store.eq

fun reads(tables: BoxOfficeTables, show: ShowId, fan: FanId) {
    // region page
    tables.bookings.page(Booking::show eq show).items
    tables.bookings.page((Booking::show eq show) and (Booking::fan eq fan), Newest).items
    tables.shows.page(order = Newest, limit = 20).items
    tables.bookings.count(Booking::fan eq fan)
    // endregion page
}
