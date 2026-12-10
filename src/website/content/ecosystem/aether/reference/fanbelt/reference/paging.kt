package content.ecosystem.aether.reference.fanbelt.reference

import boxoffice.domain.Booking
import boxoffice.domain.Order
import boxoffice.domain.ShowId
import boxoffice.domain.ViewerId
import boxoffice.store.BoxOfficeTables
import features.notes.Note
import features.notes.NoteId
import features.notes.Shown
import features.rooms.Line
import features.rooms.LineId
import features.rooms.Reader
import org.http4k.fanbelt.store.Order.Newest
import org.http4k.fanbelt.store.Table
import org.http4k.fanbelt.store.eq

fun reads(tables: BoxOfficeTables, notes: Table<NoteId, Note>, lines: Table<LineId, Line>, show: ShowId, fan: ViewerId, shown: Shown, reader: Reader) {
    // region page
    tables.bookings.page(Booking::show eq show).items
    tables.orders.page(Order::fan eq fan, Newest).items
    notes.page(order = Newest, limit = shown.value + 1).items
    lines.count(Line::room eq reader.room)
    // endregion page
}
