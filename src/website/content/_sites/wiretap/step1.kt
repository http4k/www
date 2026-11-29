package content._sites.wiretap

import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.wiretap.junit.Intercept
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(Intercept::class)
class OtelCaptureTest {
    @Test
    fun `greets the user`() {
        MyHttp4kApp()(Request(GET, "/hello"))
    }
}
