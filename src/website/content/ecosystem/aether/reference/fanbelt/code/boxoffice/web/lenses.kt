package content.ecosystem.aether.reference.fanbelt.code.boxoffice.web

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.SeatRef
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowId
import org.http4k.lens.Path
import org.http4k.lens.value

// region lenses
val showId = Path.value(ShowId).of("show")
val seat = Path.value(SeatRef).of("seat")
// endregion lenses
