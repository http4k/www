package content.ecosystem.aether.reference.fanbelt.jobs

import content.ecosystem.aether.reference.fanbelt.jobs.OrderStatus.Confirmed
import content.ecosystem.aether.reference.fanbelt.jobs.OrderStatus.Declined
import content.ecosystem.aether.reference.fanbelt.jobs.OrderStatus.Pending
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.random
import org.http4k.core.HttpHandler
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Status.Companion.PAYMENT_REQUIRED
import org.http4k.core.body.form
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.Scope
import java.util.Random
import java.util.UUID

class FanId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<FanId>(::FanId)
}

class OrderId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<OrderId>(::OrderId)
}

sealed interface Actor {
    data class Fan(val id: FanId) : Actor
    data object System : Actor
}

enum class OrderStatus { Pending, Confirmed, Declined }

data class Order(override val id: OrderId, val fan: FanId, val seats: Int, val status: OrderStatus) : Identified<OrderId>

class Orders(tables: Tables, private val random: Random) {
    private val orders = tables<OrderId, Order>(TableName.of("orders"))

    fun order(id: OrderId) = orders.get(id)

    fun place(fan: FanId, seats: Int) = Order(OrderId.random(random), fan, seats, Pending).also(orders::insert)

    fun mark(id: OrderId, status: OrderStatus) = orders.update(id) { it.copy(status = status) }
}

class OrdersFeature(private val payments: HttpHandler, random: Random) : Feature<Orders, Actor>({ tables -> Orders(tables, random) }) {
    private val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }
    private val system by rule { _, actor -> if (actor == Actor.System) Allowed(actor) else Denied }

    // region job
    val order by state(OrderId) { orders, id -> orders.order(id) }

    val checkout by operation(fan) { orders, _, seats: Int, fan ->
        val placed = orders.place(fan.id, seats)
        Changes.of(order.topic(placed.id), charge.topic(placed.id))
    }

    val charge by job(OrderId) { scope, id ->
        scope.read(order, id)?.takeIf { it.status == Pending }?.let { take(scope, it) }
    }

    private fun take(scope: Scope, order: Order) {
        val charged = payments(Request(POST, "/charge").form("order", order.id.toString()))
        when {
            charged.status.successful -> scope.execute(paid, Actor.System, order.id)
            charged.status == PAYMENT_REQUIRED -> scope.execute(declined, Actor.System, order.id)
            else -> error("Charge for ${order.id} failed: ${charged.status}")
        }
    }

    val paid by operation(system) { orders, _, id: OrderId, _ ->
        orders.mark(id, Confirmed)
        Changes.of(order.topic(id))
    }

    val declined by operation(system) { orders, _, id: OrderId, _ ->
        orders.mark(id, Declined)
        Changes.of(order.topic(id))
    }
    // endregion job
}
