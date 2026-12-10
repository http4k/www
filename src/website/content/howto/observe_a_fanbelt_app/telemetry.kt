package content.howto.observe_a_fanbelt_app

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.App
import io.lettuce.core.RedisClient
import io.opentelemetry.api.OpenTelemetry
import org.http4k.config.Environment.Companion.ENV
import org.http4k.fanbelt.bus.redis.RedisTransport
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.presence.redis.RedisPresenceBackend

fun tracedApp(openTelemetrySdk: OpenTelemetry, redis: RedisClient) {
    // region app
    val app = App(AppRuntime(openTelemetry = openTelemetrySdk)) { AppInfra(it, RedisTransport(redis), RedisPresenceBackend(redis), ENV) }
    // endregion app
}
