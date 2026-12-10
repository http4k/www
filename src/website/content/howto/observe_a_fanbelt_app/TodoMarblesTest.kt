package content.howto.observe_a_fanbelt_app

import org.http4k.core.cookie.Cookie
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.visualisation.MarbleEvents
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import org.openqa.selenium.By
import java.util.UUID

class TodoMarblesTest {
    @RegisterExtension
    val marbles = MarbleEvents()

    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler).withEvents(marbles))
    private val node = TodoApp(infra).apply { start() }

    private fun viewer(name: String) = ViewerId.of(UUID.nameUUIDFromBytes(name.toByteArray())).also { marbles.alias(it, name) }

    private fun browser(viewer: ViewerId) = ClientFilters.SetCookie(Cookie("viewer", viewer.toString()))
        .then(node.handler.toHttpHandler())
        .asFanbeltWebDriver(scheduler)
        .apply { get("http://localhost/teams/team/") }

    @Test
    fun `ann adds a todo, then bob adds the same one`() {
        PlainTenancy.create(infra, TenantId.of("team"))
        val ann = browser(viewer("ann"))
        val bob = browser(viewer("bob"))

        marbles.record {
            listOf(ann, bob).forEach {
                it.findElement(By.id("title")).sendKeys("Buy milk")
                it.findElement(By.id("add")).click()
            }
        }
    }
}
