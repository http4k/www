package content._sites.wiretap

import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.wiretap.junit.Intercept
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class TrafficCaptureTest {
    @RegisterExtension
    @JvmField
    val intercept = Intercept.http { MyHttp4kApp(http(), otel()) }

    @Test
    fun `greets the user`(http: HttpHandler) {
        http(Request(GET, "/hello"))
    }
}
