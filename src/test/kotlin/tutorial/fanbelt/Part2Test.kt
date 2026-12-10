package tutorial.fanbelt

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import content.tutorial.building_with_fanbelt.part2.App
import content.tutorial.building_with_fanbelt.part2.FanId
import content.tutorial.building_with_fanbelt.part2.fanCookie
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.PlainTenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.fanbelt.testing.webdriver.verdictAt
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.junit.jupiter.api.Test
import org.openqa.selenium.By
import java.util.UUID

class Part2Test {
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
    fun `one fan wins a seat, and releasing it frees it for everyone`() {
        val ann = browser("ann")
        val bob = browser("bob")

        ann.findElement(By.id("seat-C4")).click()
        assertThat(ann.verdictAt(By.cssSelector("p.error")), equalTo(Verdict.Accepted))

        bob.findElement(By.id("seat-C4")).click()
        assertThat(bob.verdictAt(By.cssSelector("p.error")), equalTo(Verdict.Rejected("Someone just took C4")))
        assertThat(bob.findElements(By.id("release-C4")).size, equalTo(0))

        ann.findElement(By.id("release-C4")).click()
        scheduler.runUntilIdle()

        assertThat(bob.findElement(By.id("seat-C4")).getAttribute("data-fan")!!, equalTo(""))
    }
}
