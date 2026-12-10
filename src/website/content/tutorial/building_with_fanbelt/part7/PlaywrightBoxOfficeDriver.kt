// fold
package content.tutorial.building_with_fanbelt.part7

// unfold
import com.microsoft.playwright.Playwright
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.playwright.newPage
import org.http4k.fanbelt.testing.playwright.verdictAt
import org.http4k.playwright.Http4kBrowser
import org.http4k.server.Jetty
import org.http4k.server.uri
import org.junit.jupiter.api.AfterEach
import java.util.UUID

// region playwrightDriver
class PlaywrightBoxOfficeDriver : BoxOfficeDriver, AutoCloseable {
    private val infra = AppInfra(AppRuntime())
    private val server = App(infra).asServer(Jetty(0)).start()
    private val playwright = Playwright.create()
    private val browser = Http4kBrowser(playwright.chromium().launch(), server.uri())

    init {
        Theatres.open(infra, TenantId.of("demo"), listOf("Midnight Owls"))
    }

    override fun fan(name: String): Fan = PlaywrightFan(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray())))

    override fun close() {
        playwright.close()
        server.stop()
    }

    private inner class PlaywrightFan(id: FanId) : Fan {
        private val page by lazy { browser.newPage(fanCookie(id)) }

        override fun watches(show: ShowId) {
            page.navigate("/theatres/demo/shows/$show")
            page.locator("body[data-init]").waitFor()
        }

        override fun reserves(show: ShowId, seat: SeatRef) = page.run {
            watches(show)
            verdictAt("p.error") { locator("#seat-$seat").click() }
        }

        override fun seesTaken(show: ShowId) = page.locator("#seats .seat").all()
            .filter { it.getAttribute("data-fan").orEmpty().isNotEmpty() }
            .map { SeatRef.of(it.getAttribute("id")!!.removePrefix("seat-")) }
            .toSet()
    }
}
// endregion playwrightDriver

// region playwrightTest
class BoxOfficePlaywrightTest : BoxOfficeContract {
    override val driver = PlaywrightBoxOfficeDriver()

    @AfterEach
    fun close() = driver.close()
}
// endregion playwrightTest
