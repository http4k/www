package content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Actor
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.Opening
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.tenancy.Tenancy

/**
 * The theatres that exist, each opened by the box office.
 */
class Theatres(boxOffice: BoxOfficeFeature) : Tenancy<BoxOffice, Actor>(boxOffice) {
    val open by creating { boxOffice, _, opening: Opening ->
        boxOffice.open(opening)
        Changes.none()
    }
}
