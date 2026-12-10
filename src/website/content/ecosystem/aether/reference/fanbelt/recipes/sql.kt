package content.ecosystem.aether.reference.fanbelt.recipes

import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.exposed.TenantTable
import org.http4k.fanbelt.store.exposed.exposed
import org.http4k.fanbelt.store.jooq.jooq
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jooq.impl.DSL

// region table
object RoomStats : TenantTable("room_stats") {
    val status = varchar("status", 16)
    val count = integer("count")
}
// endregion table

private val ROOM_STATS = DSL.table(DSL.name("room_stats"))

fun roomStats(tables: Tables) {
    // region usage
    tables.exposed { it.query { RoomStats.selectAll() } }                                          // filtered by tenant
    tables.exposed { it.insert(RoomStats) { row -> row[status] = "private"; row[count] = 1 } }    // tenant stamped

    tables.jooq { it.selectFrom(ROOM_STATS).fetch() }                                              // every table needs a tenant column
    // endregion usage
}
