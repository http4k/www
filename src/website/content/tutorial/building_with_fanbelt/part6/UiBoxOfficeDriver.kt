// fold
package content.tutorial.building_with_fanbelt.part6

// unfold
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.fanbelt.testing.webdriver.verdictAt
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.openqa.selenium.By
import java.util.UUID

// region uiDriver
class UiBoxOfficeDriver : BoxOfficeDriver {
    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler))
    private val node = App(infra).apply { start() }

    init {
        Theatres.open(infra, TenantId.of("demo"), listOf("Midnight Owls"))
    }

    override fun fan(name: String): Fan = UiFan(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray())))

    private inner class UiFan(id: FanId) : Fan {
        private val browser = ClientFilters.SetCookie(fanCookie(id))
            .then(node.handler.toHttpHandler())
            .asFanbeltWebDriver(scheduler)

        override fun watches(show: ShowId) = browser.get("http://localhost/theatres/demo/shows/$show")

        override fun reserves(show: ShowId, seat: SeatRef) = browser.run {
            watches(show)
            findElement(By.id("seat-$seat")).click()
            verdictAt(By.cssSelector("p.error"))
        }

        override fun seesTaken(show: ShowId) = browser.findElements(By.cssSelector("#seats .seat"))
            .filter { it.getAttribute("data-fan").orEmpty().isNotEmpty() }
            .map { SeatRef.of(it.getAttribute("id")!!.removePrefix("seat-")) }
            .toSet()
    }
}
// endregion uiDriver

// region uiTest
class BoxOfficeUiTest : BoxOfficeContract {
    override val driver = UiBoxOfficeDriver()
}
// endregion uiTest
