package content.ecosystem.aether.reference.fanbelt.code.boxoffice

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Layout
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Opening
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowTitle
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.fakes.FakePaymentProvider
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.Theatres
import org.http4k.client.JavaHttpClient
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.filter.ClientFilters.SetBaseUriFrom
import org.http4k.server.Jetty
import org.http4k.server.asServer

private val seedData = Opening(
    mapOf(
        ShowTitle.of("Midnight Owls") to Layout(rows = 8, seatsPerRow = 12),
        ShowTitle.of("The Lantern Choir") to Layout(rows = 5, seatsPerRow = 10)
    )
)

fun main() {
    val payments = FakePaymentProvider().asServer(Jetty(9200)).start()
    val runtime = AppRuntime(http = SetBaseUriFrom(Uri.of("http://localhost:${payments.port()}")).then(JavaHttpClient()))
    val demo = TenantId.of("demo")
    // region main
    val infra = AppInfra(runtime)
    val server = App(runtime) { infra }.asServer(Jetty(9000)).start()
    Theatres(BoxOfficeFeature(runtime.clock, runtime.random)).open(infra, demo, Actor.System, seedData)
    // endregion main
    Runtime.getRuntime().addShutdownHook(Thread { server.stop(); payments.stop() })
    println("Fanbelt box office on http://localhost:${server.port()}/theatres/demo/")
}
