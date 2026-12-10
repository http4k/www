package content.ecosystem.http4k.concepts.serverless

import org.http4k.core.HttpHandler
import java.io.InputStream

// region app-loader
fun interface AppLoader : (Map<String, String>) -> HttpHandler
// endregion app-loader

// region fn-handler
fun interface FnHandler<In, Ctx, Out> : (In, Ctx) -> Out
// endregion fn-handler

// region fn-loader
typealias FnLoader<Ctx> = (Map<String, String>) -> FnHandler<InputStream, Ctx, InputStream>
// endregion fn-loader

// region fn-filter
fun interface FnFilter<In, Ctx, Out> : (FnHandler<In, Ctx, Out>) -> FnHandler<In, Ctx, Out>
// endregion fn-filter
