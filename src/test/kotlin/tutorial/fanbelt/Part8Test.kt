package tutorial.fanbelt

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import content.tutorial.building_with_fanbelt.part8.App
import content.tutorial.building_with_fanbelt.part8.FanId
import content.tutorial.building_with_fanbelt.part8.Theatres
import content.tutorial.building_with_fanbelt.part8.fanCookie
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.invoke
import org.http4k.fanbelt.testing.infrastructure.InMemoryCluster
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.filter.ClientFilters
import org.http4k.testing.toHttpHandler
import org.junit.jupiter.api.Test
import org.openqa.selenium.By
import java.util.UUID

class Part8Test {
    private val cluster = InMemoryCluster()
    private val scheduler = cluster.runtime.scheduler
    private val firstInfra = cluster.node()(cluster.runtime)
    private val first = App(firstInfra).apply { start() }
    private val second = App(cluster.node()(cluster.runtime)).apply { start() }

    init {
        Theatres.open(firstInfra, TenantId.of("demo"), listOf("Midnight Owls"))
    }

    private fun browserOn(node: Node, name: String) = ClientFilters.SetCookie(fanCookie(FanId.of(UUID.nameUUIDFromBytes(name.toByteArray()))))
        .then(node.handler.toHttpHandler())
        .asFanbeltWebDriver(scheduler)
        .apply { get("http://localhost/theatres/demo/shows/midnight-owls") }

    @Test
    fun `a seat reserved on one node shows as taken on the other`() {
        val ann = browserOn(first, "ann")
        val bob = browserOn(second, "bob")

        ann.findElement(By.id("seat-C4")).click()
        scheduler.runUntilIdle()

        assertThat(bob.findElement(By.id("seat-C4")).getAttribute("data-fan")!!.isNotEmpty(), equalTo(true))
    }
}
