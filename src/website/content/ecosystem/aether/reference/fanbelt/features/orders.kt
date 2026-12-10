package content.ecosystem.aether.reference.fanbelt.features

import dev.forkhandles.values.random
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.eq
import java.util.Random

data class Order(override val id: OrderId, val show: ShowId, val fan: FanId, val seats: List<SeatRef>) : Identified<OrderId>

class Orders(private val tables: BoxOfficeTables, private val random: Random) {
    fun of(fan: FanId) = tables.orders.page(Order::fan eq fan).items

    fun checkout(show: ShowId, fan: FanId): Order? {
        val reserved = tables.bookings.page(Booking::show eq show).items.filter { it.fan == fan && it.order == null }
        if (reserved.isEmpty()) return null
        val order = Order(OrderId.random(random), show, fan, reserved.map { it.id.seat })
        tables.orders.insert(order)
        reserved.forEach { booking -> tables.bookings.update(booking.id) { it.copy(order = order.id) } }
        return order
    }
}

// region orders
class OrdersFeature(boxOffice: BoxOfficeFeature, runtime: AppRuntime) : Feature<Orders, Actor>({ tables -> Orders(BoxOfficeTables(tables), runtime.random) }) {
    val tickets by state(FanId) { orders, fan -> orders.of(fan) }

    val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    val checkout by operation(fan) { orders, _, show: ShowId, fan ->
        orders.checkout(show, fan.id) ?: return@operation Rejected(seatField, "Reserve some seats first")
        Changes.of(boxOffice.bookings.topic(show), tickets.topic(fan.id))
    }
}
// endregion orders
