package content.howto.run_fanbelt_in_production

import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.exposed.TenantTable
import org.http4k.fanbelt.store.exposed.exposed
import org.http4k.fanbelt.store.jooq.jooq
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jooq.impl.DSL

// region table
object ListStats : TenantTable("list_stats") {
    val status = varchar("status", 16)
    val count = integer("count")
}
// endregion table

private val LIST_STATS = DSL.table(DSL.name("list_stats"))

fun listStats(tables: Tables) {
    // region usage
    tables.exposed { it.query { ListStats.selectAll() } }                                          // filtered by tenant
    tables.exposed { it.insert(ListStats) { row -> row[status] = "private"; row[count] = 1 } }    // tenant stamped

    tables.jooq { it.selectFrom(LIST_STATS).fetch() }                                              // every table needs a tenant column
    // endregion usage
}
