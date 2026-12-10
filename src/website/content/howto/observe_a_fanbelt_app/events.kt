package content.howto.observe_a_fanbelt_app

import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import org.http4k.core.Filter
import org.http4k.events.EventFilter
import org.http4k.events.plus
import org.http4k.lens.RequestKey
import java.util.UUID

class ViewerId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ViewerId>(::ViewerId)
}

val principal = RequestKey.required<ViewerId>("viewer")

// region stamping
private val actingUser = ThreadLocal<ViewerId>()

val RememberActingUser = Filter { next -> { request ->
    actingUser.set(principal(request))
    try { next(request) } finally { actingUser.remove() }
} }

val AddActingUser = EventFilter { next -> { event ->
    val user = actingUser.get()
    next(if (user == null) event else event + ("user" to user.value))
} }
// endregion stamping
