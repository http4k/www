package content.ecosystem.http4k.reference.core

import org.http4k.core.Request
import org.http4k.core.Response

// region handler
typealias HttpHandler = (Request) -> Response
// endregion handler

// region filter
fun interface Filter : (HttpHandler) -> HttpHandler
// endregion filter
