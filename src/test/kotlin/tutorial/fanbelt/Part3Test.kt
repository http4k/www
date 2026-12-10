package tutorial.fanbelt

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import content.tutorial.building_with_fanbelt.part3.App
import content.tutorial.building_with_fanbelt.part3.FanId
import content.tutorial.building_with_fanbelt.part3.fanCookie
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.junit.jupiter.api.Test
import org.openqa.selenium.By
import java.util.UUID

class Part3Test {
    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler))
    private val node = App(infra).apply { start() }

    init {
        PlainTenancy.create(infra, TenantId.of("demo"))
    }

    private fun browser(name: String) = ClientFilters.SetCookie(fanCookie(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray()))))
        .then(node.handler.toHttpHandler())
        .asFanbeltWebDriver(scheduler)
        .apply { get("http://localhost/theatres/demo/") }

    @Test
    fun `fans see who else is watching, until they leave`() {
        val ann = browser("ann")
        assertThat(ann.findElements(By.cssSelector("#watching li")).size, equalTo(1))

        val bob = browser("bob")
        scheduler.runUntilIdle()
        assertThat(ann.findElements(By.cssSelector("#watching li")).size, equalTo(2))

        bob.close()
        scheduler.runUntilIdle()
        assertThat(ann.findElements(By.cssSelector("#watching li")).size, equalTo(1))
    }
}
