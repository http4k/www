package content.ecosystem.aether.reference.fanbelt.reference

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Booking
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Order
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ViewerId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.store.BoxOfficeTables
import content.ecosystem.aether.reference.fanbelt.code.features.notes.Note
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NoteId
import content.ecosystem.aether.reference.fanbelt.code.features.notes.Shown
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.Line
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.LineId
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.Reader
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
