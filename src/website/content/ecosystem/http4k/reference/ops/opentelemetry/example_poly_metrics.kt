package content.ecosystem.http4k.reference.opentelemetry

import io.opentelemetry.sdk.OpenTelemetrySdk
import io.opentelemetry.sdk.metrics.SdkMeterProvider
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader
import org.http4k.client.JavaHttpClient
import org.http4k.core.ContentType.Companion.TEXT_EVENT_STREAM
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.OpenTelemetryMetrics
import org.http4k.filter.PolyFilters
import org.http4k.lens.accept
import org.http4k.routing.bindHttp
import org.http4k.routing.bindSse
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.routing.sse
import org.http4k.server.Undertow
import org.http4k.server.asServer
import org.http4k.sse.SseMessage
import org.http4k.sse.SseResponse

fun main() {
    // test only: this sets up the metrics provider to something we can read
    val inMemoryMetricReader = InMemoryMetricReader.create()

    OpenTelemetrySdk.builder()
        .setMeterProvider(
            SdkMeterProvider.builder()
                .registerMetricReader(inMemoryMetricReader)
                .build()
        )
        .buildAndRegisterGlobal()

    val http = routes("/hello" bindHttp GET to { Response(OK).body("hello") })

    val sse = sse("/stream" bindSse {
        SseResponse { sse ->
            sse.send(SseMessage.Data("hello"))
            sse.close()
        }
    })

    // apply metrics filters to both the HTTP and SSE sides of a PolyHandler
    val app = PolyFilters.OpenTelemetryMetrics.RequestCounter()
        .then(PolyFilters.OpenTelemetryMetrics.RequestTimer())
        .then(poly(http, sse))

    val server = app.asServer(Undertow(0)).start()
    val client = JavaHttpClient()

    // make some calls
    repeat(5) {
        client(Request(GET, "http://localhost:${server.port()}/hello"))
        client(Request(GET, "http://localhost:${server.port()}/stream").accept(TEXT_EVENT_STREAM))
    }

    server.stop()

    // see some results
    inMemoryMetricReader.collectAllMetrics().forEach {
        println("metric: " + it.name + ", value: " +
            (it.longSumData.points.takeIf { it.isNotEmpty() } ?: it.histogramData.points)
        )
    }
}
