package content.ecosystem.aether.reference.fanbelt.testing

import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.visualisation.MarbleEvents
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.fanbelt.testing.webdriver.verdictAt
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.http4k.webdriver.datastar.DatastarWebDriver
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import org.openqa.selenium.By

// region browser
fun Node.browserFor(fan: Actor.Fan, scheduler: TestScheduler) = ClientFilters.SetCookie(fanCookie(fan))
    .then(handler.toHttpHandler())
    .asFanbeltWebDriver(scheduler)

class UiFan(private val browser: DatastarWebDriver) : Fan {
    override fun watches(show: ShowId) = browser.get("http://localhost/theatres/acme/shows/$show")

    override fun reserves(show: ShowId, seat: SeatRef): Verdict = browser.run {
        watches(show)
        findElement(By.id("seat-$seat")).click()
        verdictAt(By.cssSelector("p.error"))
    }

    override fun seesTaken(show: ShowId) = browser.findElements(By.cssSelector("#seats .seat"))
        .filter { it.getAttribute("data-fan").orEmpty().isNotEmpty() }
        .map { SeatRef.of(it.getAttribute("id")!!.removePrefix("seat-")) }
        .toSet()
}
// endregion browser

// region attached
class UiBoxOfficeDriver : BoxOfficeDriver {
    private val scheduler = TestScheduler()
    private val runtime = TestRuntime(scheduler)
    private val infra = AppInfra(runtime)
    private val node = App(runtime) { infra }.apply { start() }
    private val tenant = TestTenant(infra, TenantId.of("acme"))
    private val boxOffice = BoxOfficeFeature(runtime.random)

    init {
        tenant.given(Theatres(boxOffice).open, Actor.System, Opening(listOf("Midnight Owls")))
    }

    override fun show(title: String) = tenant.read(boxOffice.shows).single { it.title == title }.id

    override fun fan(name: String): Fan = UiFan(node.browserFor(fanNamed(name), scheduler))
}

class BoxOfficeUiTest : BoxOfficeContract {
    override val driver = UiBoxOfficeDriver()
}
// endregion attached

// region marbles
class BoxOfficeMarblesTest {
    @RegisterExtension
    val marbles = MarbleEvents()

    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler).withEvents(marbles))
    private val node = App(infra.runtime) { infra }.apply { start() }
    private val tenant = TestTenant(infra, TenantId.of("acme"))
    private val boxOffice = BoxOfficeFeature(infra.runtime.random)

    @Test
    fun `ann reserves a seat while bob watches`() {
        tenant.given(Theatres(boxOffice).open, Actor.System, Opening(listOf("Midnight Owls")))
        val show = tenant.read(boxOffice.shows).single().id
        val ann = UiFan(node.browserFor(fanNamed("ann"), scheduler))
        val bob = UiFan(node.browserFor(fanNamed("bob"), scheduler))
        bob.watches(show)

        marbles.record { ann.reserves(show, SeatRef.of("A1")) }
    }
}
// endregion marbles
