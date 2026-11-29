package content._sites.wiretap

import org.http4k.server.JettyLoom
import org.http4k.server.asServer
import org.http4k.wiretap.LocalTarget
import org.http4k.wiretap.Wiretap

fun main() {
    val wiretap = Wiretap(LocalTarget { MyHttp4kApp() })
    wiretap.asServer(JettyLoom(8080)).start()
}
