package content.ecosystem.aether.reference.fanbelt.testing

import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.playwright.newPage
import org.http4k.fanbelt.testing.playwright.verdictAt
import org.http4k.playwright.Http4kBrowser
import org.http4k.server.Jetty
import org.http4k.server.uri
import org.junit.jupiter.api.AfterEach

// region playwright
class PlaywrightBoxOfficeDriver : BoxOfficeDriver, AutoCloseable {
    private val infra = AppInfra(AppRuntime())
    private val server = App(infra.runtime) { infra }.asServer(Jetty(0)).start()
    private val playwright = Playwright.create()
    private val browser = Http4kBrowser(playwright.chromium().launch(), server.uri())
    private val boxOffice = BoxOfficeFeature(infra.runtime.random)
    private val acme = TenantId.of("acme")

    init {
        Theatres(boxOffice).open(infra, acme, Actor.System, Opening(listOf("Midnight Owls")))
    }

    override fun show(title: String) = infra.scope(acme).read(boxOffice.shows).single { it.title == title }.id

    override fun fan(name: String): Fan = PlaywrightFan(browser.newPage(fanCookie(fanNamed(name))))

    override fun close() {
        playwright.close()
        server.stop()
    }
}

class PlaywrightFan(private val page: Page) : Fan {
    override fun watches(show: ShowId) {
        page.navigate("/theatres/acme/shows/$show")
        page.locator("body[data-init]").waitFor()
    }

    override fun reserves(show: ShowId, seat: SeatRef): Verdict = page.run {
        watches(show)
        verdictAt("p.error") { locator("#seat-$seat").click() }
    }

    override fun seesTaken(show: ShowId) = page.locator("#seats .seat").all()
        .filter { it.getAttribute("data-fan").orEmpty().isNotEmpty() }
        .map { SeatRef.of(it.getAttribute("id")!!.removePrefix("seat-")) }
        .toSet()
}

class BoxOfficePlaywrightTest : BoxOfficeContract {
    override val driver = PlaywrightBoxOfficeDriver()

    @AfterEach
    fun close() = driver.close()
}
// endregion playwright
