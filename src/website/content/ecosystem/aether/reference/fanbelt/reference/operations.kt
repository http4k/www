package content.ecosystem.aether.reference.fanbelt.reference

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ViewerId
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import java.util.UUID

class SavedId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<SavedId>(::SavedId)
}

data class Saved(override val id: SavedId, val fan: ViewerId) : Identified<SavedId>

class Wishlists(tables: Tables) {
    private val saved = tables<SavedId, Saved>(TableName.of("saved"))

    fun of(fan: ViewerId) = saved.page(Saved::fan eq fan).items

    fun clear(fan: ViewerId) = saved.delete(Saved::fan eq fan)
}

class WishlistFeature : Feature<Wishlists, Actor>({ tables -> Wishlists(tables) }) {
    val wishlist by state(ViewerId) { wishlists, fan -> wishlists.of(fan) }

    val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    // region clear
    val clear by operation(fan) { wishlists, _, fan ->
        wishlists.clear(fan.id)
        Changes.of(wishlist.topic(fan.id))
    }
    // endregion clear
}
