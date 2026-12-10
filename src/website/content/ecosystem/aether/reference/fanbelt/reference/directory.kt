package content.ecosystem.aether.reference.fanbelt.reference

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import org.http4k.fanbelt.store.Cursor
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace

class TheatreName private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<TheatreName>(::TheatreName)
}

class City private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<City>(::City)
}

// region theatre
data class Theatre(override val id: TenantId, val name: TheatreName, val city: City) : Identified<TenantId>
// endregion theatre

data class TheatreOpening(val name: TheatreName, val city: City)

val THEATRES = TableName.of("theatres")

class TheatreTables(tables: Tables) {
    val tenant = tables.tenant
    val theatre = tables<TenantId, Theatre>(THEATRES)
}

fun theatreDirectory(tables: TheatreTables, workspace: Workspace, opening: TheatreOpening, name: TheatreName, london: City, after: Cursor?) {
    // region usage
    // in a tenant
    tables.theatre.insert(Theatre(tables.tenant, opening.name, opening.city))
    tables.theatre.update(tables.tenant) { it.copy(name = name) }

    // across every tenant
    workspace.directory(THEATRES, Theatre::class) { it.page(Theatre::city eq london, after = after, limit = 20) }
    // endregion usage
}
