package content.ecosystem.aether.reference.fanbelt.storage

import content.ecosystem.aether.reference.fanbelt.running.App
import content.ecosystem.aether.reference.fanbelt.running.OrdersJson
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.exposed.ExposedBackend
import org.http4k.fanbelt.store.jooq.JooqBackend
import org.http4k.fanbelt.store.postgres.PostgresDatabase
import org.http4k.fanbelt.store.postgres.PostgresSchema
import javax.sql.DataSource

fun exposed(dataSource: DataSource) =
    // region exposed
    App { runtime ->
        AppInfra(runtime) { ExposedBackend(dataSource, PostgresDatabase(), runtime.events).storage(OrdersJson) }
    }
    // endregion exposed

fun jooq(dataSource: DataSource) =
    // region jooq
    App { runtime ->
        AppInfra(runtime) { JooqBackend(dataSource, PostgresDatabase(), runtime.events).storage(OrdersJson) }
    }
    // endregion jooq

// region migration
fun migrate(dataSource: DataSource) {
    val statements = PostgresSchema.tenants() + PostgresSchema.documents(TableName.of("orders")) + PostgresSchema.jobs()

    dataSource.connection.use { connection ->
        connection.createStatement().use { statement -> statements.forEach(statement::execute) }
    }
}
// endregion migration
