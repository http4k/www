package content.ecosystem.http4k.concepts.websockets

import org.http4k.core.Request
import org.http4k.routing.RouteMatcher
import org.http4k.routing.RoutingHandler
import org.http4k.websocket.WsMessage
import org.http4k.websocket.WsResponse
import org.http4k.websocket.WsStatus
import org.http4k.websocket.WsStatus.Companion.NORMAL

// region websocket
interface Websocket {
    fun send(message: WsMessage)
    fun close(status: WsStatus = NORMAL)
    fun onError(fn: (Throwable) -> Unit)
    fun onClose(fn: (WsStatus) -> Unit)
    fun onMessage(fn: (WsMessage) -> Unit)
}
// endregion websocket

// region consumer
typealias WsConsumer = (Websocket) -> Unit
// endregion consumer

// region handler
typealias WsHandler = (Request) -> WsResponse
// endregion handler

// region filter
fun interface WsFilter : (WsHandler) -> WsHandler
// endregion filter

// region routing
class RoutingWsHandler(
    routes: List<RouteMatcher<WsResponse, WsFilter>>
) : RoutingHandler<WsResponse, WsFilter, RoutingWsHandler>(routes, ::RoutingWsHandler)
// endregion routing
