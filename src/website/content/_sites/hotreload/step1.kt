package content._sites.hotreload

import org.http4k.core.HttpHandler
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.hotreload.HotReloadable

class ExampleHttpApp : HotReloadable<HttpHandler> {
    override fun create() =
        { _: Request -> Response(Status.OK).body("Hello, World!") }
}
