package content.howto.observe_a_fanbelt_app

import content.ecosystem.aether.reference.fanbelt.code.features.ViewerId
import content.ecosystem.aether.reference.fanbelt.code.features.principal
import org.http4k.core.Filter
import org.http4k.events.EventFilter
import org.http4k.events.plus

// region stamping
private val actingUser = ThreadLocal<ViewerId>()

val RememberActingUser = Filter { next -> { request ->
    actingUser.set(principal(request).id)
    try { next(request) } finally { actingUser.remove() }
} }

val AddActingUser = EventFilter { next -> { event ->
    val user = actingUser.get()
    next(if (user == null) event else event + ("user" to user.value))
} }
// endregion stamping
