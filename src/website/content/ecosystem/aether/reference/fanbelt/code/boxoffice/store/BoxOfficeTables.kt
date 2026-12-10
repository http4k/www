package content.ecosystem.aether.reference.fanbelt.code.boxoffice.store

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Booking
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Order
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.OrderId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Show
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowId
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowSeat
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke

// region tables
class BoxOfficeTables(tables: Tables) {
    val shows = tables<ShowId, Show>(SHOWS)
    val bookings = tables<ShowSeat, Booking>(BOOKINGS)
    val orders = tables<OrderId, Order>(ORDERS)

    companion object {
        val SHOWS = TableName.of("shows")
        val BOOKINGS = TableName.of("bookings")
        val ORDERS = TableName.of("orders")
    }
}
// endregion tables
