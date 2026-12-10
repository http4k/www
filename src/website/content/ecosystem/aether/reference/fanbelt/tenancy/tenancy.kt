package content.ecosystem.aether.reference.fanbelt.tenancy

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.random
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.Tenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.create
import java.util.Random
import java.util.UUID

class FanId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<FanId>(::FanId)
}

class ShowId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ShowId>(::ShowId)
}

class ShowTitle private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<ShowTitle>(::ShowTitle)
}

// region domain
sealed interface Actor {
    data class Fan(val id: FanId) : Actor
    data object System : Actor
}

data class Show(override val id: ShowId, val title: ShowTitle) : Identified<ShowId>

data class Opening(val shows: List<ShowTitle>)

class Programme(tables: Tables, private val random: Random) {
    private val shows = tables<ShowId, Show>(TableName.of("shows"))

    fun open(opening: Opening) = opening.shows.forEach { shows.insert(Show(ShowId.random(random), it)) }
}
// endregion domain

// region tenancy
class Theatres(random: Random) : Tenancy<Programme, Actor>({ tables -> Programme(tables, random) }) {
    val open by creating { programme, _, opening: Opening ->
        programme.open(opening)
        Changes.none()
    }

    val close by deleting { _, actor -> if (actor == Actor.System) Allowed(Unit) else Denied }
}
// endregion tenancy

fun theatres(infra: AppInfra, random: Random, demo: TenantId, id: TenantId, opening: Opening) {
    // region usage
    val theatres = Theatres(random)
    theatres.open(infra, demo, Actor.System, Opening(listOf(ShowTitle.of("Midnight Owls"))))
    theatres.close(infra, demo, Actor.System)
    val workspace = Workspace(infra, "/theatres/{theatre}")
    workspace.create(theatres.open, id, Actor.System, opening)   // in a route
    // endregion usage
}
