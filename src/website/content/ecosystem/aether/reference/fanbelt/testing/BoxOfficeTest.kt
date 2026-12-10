package content.ecosystem.aether.reference.fanbelt.testing

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.random
import dev.forkhandles.values.regex
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.Tenancy
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.junit.jupiter.api.Test
import java.util.Random
import java.util.UUID

class FanId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<FanId>(::FanId)
}

class ShowId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ShowId>(::ShowId)
}

class SeatRef private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<SeatRef>(::SeatRef, "[A-Z][0-9]{1,2}".regex)
}

class ShowSeat private constructor(value: String) : StringValue(value) {
    val show get() = ShowId.parse(value.substringBefore(':'))
    val seat get() = SeatRef.of(value.substringAfter(':'))

    companion object : StringValueFactory<ShowSeat>(::ShowSeat, "[0-9a-f-]{36}:[A-Z][0-9]{1,2}".regex)
}

fun ShowSeat(show: ShowId, seat: SeatRef) = ShowSeat.of("$show:$seat")

sealed interface Actor {
    data class Fan(val id: FanId) : Actor
    data object System : Actor
}

data class Show(override val id: ShowId, val title: String) : Identified<ShowId>

data class Booking(override val id: ShowSeat, val fan: FanId, val show: ShowId = id.show) : Identified<ShowSeat>

data class Opening(val shows: List<String>)

class BoxOffice(tables: Tables, private val random: Random) {
    private val shows = tables<ShowId, Show>(TableName.of("shows"))
    private val bookings = tables<ShowSeat, Booking>(TableName.of("bookings"))

    fun open(opening: Opening) = opening.shows.forEach { shows.insert(Show(ShowId.random(random), it)) }

    fun shows() = shows.page().items

    fun bookings(show: ShowId) = bookings.page(Booking::show eq show).items

    fun booking(pick: ShowSeat) = bookings.get(pick)

    fun reserve(pick: ShowSeat, fan: FanId) = bookings.insert(Booking(pick, fan))
}

class BoxOfficeFeature(random: Random) : Feature<BoxOffice, Actor>({ tables -> BoxOffice(tables, random) }) {
    val shows by state { it.shows() }
    val bookings by state(ShowId) { boxOffice, show -> boxOffice.bookings(show) }
    val watching by presence(FanId, ShowId)

    val fan by rule { _, actor -> if (actor is Actor.Fan) Allowed(actor) else Denied }

    val watch by visit(fan) { scope, _, show: ShowId, fan -> scope.join(watching, fan.id, show) }

    val reserve by operation(fan) { boxOffice, _, pick: ShowSeat, fan ->
        if (boxOffice.booking(pick) != null) return@operation Rejected(FieldName.of("seat"), "Someone just took ${pick.seat}")
        boxOffice.reserve(pick, fan.id)
        Changes.of(bookings.topic(pick.show))
    }
}

class Theatres(boxOffice: BoxOfficeFeature) : Tenancy<BoxOffice, Actor>(boxOffice) {
    val open by creating { boxOffice, _, opening: Opening ->
        boxOffice.open(opening)
        Changes.none()
    }
}

// region test
class BoxOfficeTest {
    private val runtime = TestRuntime()
    private val tenant = TestTenant(runtime)
    private val boxOffice = BoxOfficeFeature(runtime.random)
    private val theatres = Theatres(boxOffice)

    private val ann = Actor.Fan(FanId.of(UUID.randomUUID()))
    private val bob = Actor.Fan(FanId.of(UUID.randomUUID()))

    @Test
    fun `a seat goes to the first fan who reserves it, and everyone watching sees it go`() = with(tenant) {
        given(theatres.open, Actor.System, Opening(listOf("Midnight Owls")))
        val show = read(boxOffice.shows).single().id
        val a1 = ShowSeat(show, SeatRef.of("A1"))

        val watching = open(boxOffice.watch, bob, show)
        assertThat(read(boxOffice.watching, show).keys, equalTo(setOf(bob.id)))
        assertThat(read(boxOffice.bookings, show), equalTo(emptyList()))

        assertThat(execute(boxOffice.reserve, ann, a1), equalTo(Verdict.Accepted))
        assertThat(execute(boxOffice.reserve, bob, a1), equalTo(Verdict.Rejected(setOf("Someone just took A1"))))
        assertThat(read(boxOffice.bookings, show).map { it.fan }, equalTo(listOf(ann.id)))

        watching.close()
    }
}
// endregion test
