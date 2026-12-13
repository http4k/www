package content.ecosystem.aether.reference.fanbelt.backplane

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import content.ecosystem.aether.reference.fanbelt.running.App
import content.ecosystem.aether.reference.fanbelt.running.OrdersJson
import org.http4k.config.Environment.Companion.ENV
import org.http4k.core.Uri
import org.http4k.fanbelt.bus.postgres.PostgresTransport
import org.http4k.fanbelt.bus.redis.RedisTransport
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.presence.redis.RedisPresenceBackend
import org.http4k.fanbelt.store.exposed.ExposedBackend
import org.http4k.fanbelt.store.mysql.MySqlDatabase
import org.http4k.fanbelt.store.postgres.PostgresDatabase
import org.http4k.server.Jetty

fun postgresNode() {
    // region postgres
    val dataSource = HikariDataSource(HikariConfig().apply { jdbcUrl = "jdbc:postgresql://localhost:5432/boxoffice" })

    App { runtime ->
        val backend = ExposedBackend(dataSource, PostgresDatabase(), runtime.events)
        AppInfra(runtime, PostgresTransport(dataSource), backend.presence(), ENV) { backend.storage(OrdersJson) }
    }.asServer(Jetty(9000)).start()
    // endregion postgres
}

fun mySqlNode() {
    // region redis
    val dataSource = HikariDataSource(HikariConfig().apply { jdbcUrl = "jdbc:mysql://localhost:3306/boxoffice" })
    val redis = Uri.of("redis://localhost:6379")

    App { runtime ->
        AppInfra(runtime, RedisTransport(redis), RedisPresenceBackend(redis), ENV) {
            ExposedBackend(dataSource, MySqlDatabase(), runtime.events).storage(OrdersJson)
        }
    }.asServer(Jetty(9000)).start()
    // endregion redis
}
