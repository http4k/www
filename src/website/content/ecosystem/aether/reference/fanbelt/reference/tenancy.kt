package content.ecosystem.aether.reference.fanbelt.reference

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Layout
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Opening
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowTitle
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOffice
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.Tenancy
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace

// region tenancy
class Theatres(boxOffice: BoxOfficeFeature) : Tenancy<BoxOffice, Actor>(boxOffice) {
    val open by creating { boxOffice, _, opening: Opening ->
        boxOffice.open(opening)
        Changes.none()
    }

    val close by deleting { _, actor -> if (actor == Actor.System) Allowed(Unit) else Denied }
}
// endregion tenancy

fun theatres(infra: AppInfra, boxOffice: BoxOfficeFeature, demo: TenantId, title: ShowTitle, layout: Layout, id: TenantId, opening: Opening) {
    // region usage
    val theatres = Theatres(boxOffice)
    theatres.open(infra, demo, Actor.System, Opening(mapOf(title to layout)))
    theatres.close(infra, demo, Actor.System)
    val workspace = Workspace(infra, "/theatres/{theatre}")
    workspace.create(theatres.open, id, Actor.System, opening)   // in a route
    // endregion usage
}
