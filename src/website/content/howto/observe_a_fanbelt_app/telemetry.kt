package content.howto.observe_a_fanbelt_app

import io.opentelemetry.api.OpenTelemetry
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime

fun tracedInfra(openTelemetrySdk: OpenTelemetry): AppInfra {
    // region app
    val runtime = AppRuntime(openTelemetry = openTelemetrySdk)
    val infra = AppInfra(runtime)
    // endregion app
    return infra
}
