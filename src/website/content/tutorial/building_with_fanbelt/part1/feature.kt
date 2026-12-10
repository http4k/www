// fold
package content.tutorial.building_with_fanbelt.part1

// unfold
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.state.topic

// region feature
object BoxOfficeFeature : Feature<BoxOffice, Unit>(::BoxOffice) {
    val taken by state { boxOffice -> boxOffice.taken() }

    val reserve by operation { boxOffice, _, seat: SeatRef ->
        boxOffice.reserve(seat)
        Changes.of(taken.topic())
    }
}
// endregion feature
