package content._sites.wiretap

import io.opentelemetry.api.OpenTelemetry
import org.http4k.client.JavaHttpClient
import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.OpenTelemetryTracing
import org.http4k.filter.ServerFilters
import org.http4k.routing.bind
import org.http4k.routing.routes

fun MyHttp4kApp(
    http: HttpHandler = JavaHttpClient(),
    otel: OpenTelemetry = OpenTelemetry.noop()
): HttpHandler = ServerFilters.OpenTelemetryTracing(otel)
    .then(routes("/hello" bind GET to { Response(OK).body("hello!") }))
