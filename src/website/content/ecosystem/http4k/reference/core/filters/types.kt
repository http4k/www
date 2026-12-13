package content.ecosystem.http4k.reference.core

// region filter
fun interface Filter : (HttpHandler) -> HttpHandler
// endregion filter
