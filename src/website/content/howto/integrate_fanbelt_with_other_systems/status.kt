package content.howto.integrate_fanbelt_with_other_systems

import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.filter.ClientFilters
import java.time.Clock
import java.time.Duration.ofMinutes

data class ServiceStatus(val message: String) {
    companion object {
        val UNKNOWN = ServiceStatus("Unknown")
    }
}

// region feature
class StatusFeature(private val http: HttpHandler, private val clock: Clock) : Feature<Unit, Unit>({ }) {
    val current by derived { ctx ->
        ctx.stale(at = clock.instant() + ofMinutes(1))
        val response = http(Request(GET, "/status/${ctx.tenant}"))
        if (response.status.successful) ServiceStatus(response.bodyString()) else ServiceStatus.UNKNOWN
    }
}
// endregion feature

fun statusFeature(runtime: AppRuntime, statusService: Uri) =
    // region client
    StatusFeature(ClientFilters.SetBaseUriFrom(statusService).then(runtime.http), runtime.clock)
    // endregion client
