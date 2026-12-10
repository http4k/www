package content.ecosystem.http4k.concepts.`server-sent-events`

import org.http4k.core.Request
import org.http4k.routing.RouteMatcher
import org.http4k.routing.RoutingHandler
import org.http4k.sse.SseMessage
import org.http4k.sse.SseResponse

// region sse
interface Sse : AutoCloseable {
    val connectRequest: Request
    fun send(message: SseMessage): Sse
    override fun close()
    fun onClose(fn: () -> Unit): Sse
}
// endregion sse

// region consumer
typealias SseConsumer = (Sse) -> Unit
// endregion consumer

// region handler
typealias SseHandler = (Request) -> SseResponse
// endregion handler

// region filter
fun interface SseFilter : (SseHandler) -> SseHandler
// endregion filter

// region routing
class RoutingSseHandler(
    routes: List<RouteMatcher<SseResponse, SseFilter>>
) : RoutingHandler<SseResponse, SseFilter, RoutingSseHandler>(routes, ::RoutingSseHandler)
// endregion routing
