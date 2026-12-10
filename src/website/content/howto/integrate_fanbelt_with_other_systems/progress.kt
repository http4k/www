package content.howto.integrate_fanbelt_with_other_systems

import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import org.http4k.core.HttpHandler
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.tenancy.Scope
import org.http4k.core.body.form
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import content.howto.integrate_fanbelt_with_other_systems.OrderStatus.Cancelled
import content.howto.integrate_fanbelt_with_other_systems.OrderStatus.Charging
import content.howto.integrate_fanbelt_with_other_systems.OrderStatus.Declined
import content.howto.integrate_fanbelt_with_other_systems.OrderStatus.Paid
import content.howto.integrate_fanbelt_with_other_systems.OrderStatus.Pending
import java.util.UUID

class OrderId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<OrderId>(::OrderId)
}

class CustomerId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<CustomerId>(::CustomerId)
}

sealed interface Actor {
    data class Customer(val id: CustomerId) : Actor
    data object System : Actor
}

enum class OrderStatus { Pending, Charging, Paid, Declined, Cancelled }

data class Order(override val id: OrderId, val customer: CustomerId, val status: OrderStatus) : Identified<OrderId>

class Orders(tables: Tables) {
    private val orders = tables<OrderId, Order>(TableName.of("orders"))

    fun order(id: OrderId) = orders.get(id)

    fun mark(id: OrderId, status: OrderStatus) = orders.update(id) { it.copy(status = status) }
}

class OrdersFeature(private val http: HttpHandler) : Feature<Orders, Actor>({ tables -> Orders(tables) }) {
    private val system by rule { _, actor -> if (actor == Actor.System) Allowed(actor) else Denied }

    val order by state(OrderId) { orders, id -> orders.order(id) }

    // region cancel
    val cancel by operation { orders, actor, id: OrderId ->
        val order = orders.order(id)
        if (actor !is Actor.Customer || order?.customer != actor.id) return@operation Denied
        if (order.status != Pending) return@operation Rejected(FieldName.of("order"), "This order can't be cancelled now")
        orders.mark(id, Cancelled)
        Changes.of(this.order.topic(id))
    }
    // endregion cancel

    val charging by operation(system) { orders, _, id: OrderId, _ ->
        if (orders.order(id)?.status != Pending) return@operation Rejected(FieldName.of("order"), "Already charging")
        orders.mark(id, Charging)
        Changes.of(order.topic(id))
    }

    val paid by operation(system) { orders, _, id: OrderId, _ ->
        if (orders.order(id)?.status != Charging) return@operation Changes.none()
        orders.mark(id, Paid)
        Changes.of(order.topic(id))
    }

    val declined by operation(system) { orders, _, id: OrderId, _ ->
        if (orders.order(id)?.status != Charging) return@operation Changes.none()
        orders.mark(id, Declined)
        Changes.of(order.topic(id))
    }

    // region charge
    val charge by job(OrderId) { scope, id ->
        val order = scope.read(order, id)?.takeIf { it.status == Pending || it.status == Charging } ?: return@job
        if (order.status == Pending) scope.execute(charging, Actor.System, id)
        take(scope, order)
    }
    // endregion charge

    private fun take(scope: Scope, order: Order) {
        val charged = http(Request(POST, "/charge").form("order", order.id.toString()))
        scope.execute(if (charged.status.successful) paid else declined, Actor.System, order.id)
    }
}
