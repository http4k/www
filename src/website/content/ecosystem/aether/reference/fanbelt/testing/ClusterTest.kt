package content.ecosystem.aether.reference.fanbelt.testing

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.eventually
import org.http4k.fanbelt.testing.infrastructure.InMemoryCluster
import org.http4k.fanbelt.testing.infrastructure.dies
import org.junit.jupiter.api.Test

// region cluster
class ClusterTest {
    private val cluster = InMemoryCluster()
    private val scheduler = cluster.runtime.scheduler
    private val firstInfra = cluster.node()(cluster.runtime)
    private val first = App(cluster.runtime) { firstInfra }.apply { start() }
    private val second = App(cluster.runtime, cluster.node()).apply { start() }
    private val tenant = TestTenant(firstInfra, TenantId.of("acme"))
    private val boxOffice = BoxOfficeFeature(cluster.runtime.random)

    @Test
    fun `fans on different nodes see the same seats`() {
        tenant.given(Theatres(boxOffice).open, Actor.System, Opening(listOf("Midnight Owls")))
        val show = tenant.read(boxOffice.shows).single().id
        val ann = UiFan(first.browserFor(fanNamed("ann"), scheduler))
        val bob = UiFan(second.browserFor(fanNamed("bob"), scheduler))
        bob.watches(show)

        assertThat(ann.reserves(show, SeatRef.of("A1")), equalTo(Verdict.Accepted))
        eventually { assertThat(bob.seesTaken(show), equalTo(setOf(SeatRef.of("A1")))) }

        first.dies()

        assertThat(bob.reserves(show, SeatRef.of("A2")), equalTo(Verdict.Accepted))
    }
}
// endregion cluster
