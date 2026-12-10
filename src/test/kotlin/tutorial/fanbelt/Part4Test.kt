package tutorial.fanbelt

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import content.tutorial.building_with_fanbelt.part4.App
import content.tutorial.building_with_fanbelt.part4.FanId
import content.tutorial.building_with_fanbelt.part4.Theatres
import content.tutorial.building_with_fanbelt.part4.fanCookie
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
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

class Part4Test {
    private val scheduler = TestScheduler()
    private val infra = AppInfra(TestRuntime(scheduler))
    private val node = App(infra).apply { start() }

    init {
        Theatres.open(infra, TenantId.of("demo"), listOf("Midnight Owls", "The Lantern Choir"))
    }

    private fun browserAt(name: String, show: String) = ClientFilters.SetCookie(fanCookie(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray()))))
        .then(node.handler.toHttpHandler())
        .asFanbeltWebDriver(scheduler)
        .apply {
            get("http://localhost/theatres/demo/")
            findElements(By.cssSelector("#shows a")).first { it.text == show }.click()
        }

    @Test
    fun `a reservation shows at its own show, and no other`() {
        val ann = browserAt("ann", "Midnight Owls")
        val bob = browserAt("bob", "Midnight Owls")
        val cat = browserAt("cat", "The Lantern Choir")

        ann.findElement(By.id("seat-C4")).click()
        scheduler.runUntilIdle()

        assertThat(bob.findElement(By.id("seat-C4")).getAttribute("data-fan")!!.isNotEmpty(), equalTo(true))
        assertThat(cat.findElement(By.id("seat-C4")).getAttribute("data-fan")!!, equalTo(""))
        assertThat(bob.findElements(By.cssSelector("#watching li")).size, equalTo(2))
    }
}
