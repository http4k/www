package content._sites.postbox

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.http4k.postbox.storage.jdbc.JdbcPostboxSchema
import org.http4k.postbox.TransactionalPostbox
import org.http4k.postbox.storage.jdbc.PostboxTransactor

fun postboxStorage(): TransactionalPostbox {
    val dataSource = HikariDataSource(HikariConfig().apply {
        jdbcUrl = "jdbc:postgresql://localhost:5432/postgres"
    })
    JdbcPostboxSchema.create(dataSource)
    return PostboxTransactor(dataSource)
}
