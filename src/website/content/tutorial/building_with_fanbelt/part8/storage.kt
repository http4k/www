// fold
package content.tutorial.building_with_fanbelt.part8

// unfold
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.postgres.PostgresSchema
import org.http4k.fanbelt.withFanbeltMappings
import org.http4k.format.ConfigurableMoshi
import org.http4k.format.standardConfig
import org.http4k.format.value
import javax.sql.DataSource

// region json
object BoxOfficeJson : ConfigurableMoshi(
    standardConfig(KotlinJsonAdapterFactory())
        .withFanbeltMappings()
        .value(ShowId)
        .value(ShowSeat)
        .value(FanId)
        .done()
)
// endregion json

// region migration
fun migrate(dataSource: DataSource) {
    val statements = PostgresSchema.tenants() +
        PostgresSchema.documents(TableName.of("shows")) +
        PostgresSchema.documents(TableName.of("bookings")) +
        PostgresSchema.jobs() +
        PostgresSchema.presence() +
        "CREATE INDEX IF NOT EXISTS bookings_show ON bookings ((doc -> 'show'))"

    dataSource.connection.use { connection ->
        connection.createStatement().use { statement -> statements.forEach(statement::execute) }
    }
}
// endregion migration
