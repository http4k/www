package tutorial.fanbelt

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.containsSubstring
import content.tutorial.building_with_fanbelt.part1.App
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.testing.toHttpHandler
import org.junit.jupiter.api.Test
import org.openqa.selenium.By

class Part1Test {
    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler))
    private val node = App(infra).apply { start() }

    init {
        PlainTenancy.create(infra, TenantId.of("demo"))
    }

    private fun browser() = node.handler.toHttpHandler().asFanbeltWebDriver(scheduler).apply { get("http://localhost/theatres/demo/") }

    @Test
    fun `a seat one fan reserves shows as taken for another`() {
        val ann = browser()
        val bob = browser()

        ann.findElement(By.id("seat-C4")).click()
        scheduler.runUntilIdle()

        assertThat(bob.findElement(By.id("seat-C4")).getAttribute("class")!!, containsSubstring("taken"))
    }
}
