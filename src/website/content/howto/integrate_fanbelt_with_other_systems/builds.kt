package content.howto.integrate_fanbelt_with_other_systems

import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import content.howto.integrate_fanbelt_with_other_systems.BuildsJson.json
import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.random
import dev.forkhandles.values.regex
import org.http4k.core.Method.POST
import org.http4k.core.then
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.feature.zip
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.input.Statuses
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.Order.Newest
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.withFanbeltMappings
import org.http4k.filter.ServerFilters
import org.http4k.filter.ServerFilters.CatchLensFailure
import org.http4k.format.ConfigurableMoshi
import org.http4k.format.standardConfig
import org.http4k.routing.bind
import org.http4k.routing.routes
import java.util.Random
import java.util.UUID

class BuildId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<BuildId>(::BuildId)
}

class Commit private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<Commit>(::Commit, "[0-9a-f]{7,40}".regex)
}

enum class BuildStatus { Passing, Failing, Running }

data class Build(override val id: BuildId, val status: BuildStatus, val commit: Commit) : Identified<BuildId>

object BuildsJson : ConfigurableMoshi(standardConfig(KotlinJsonAdapterFactory()).withFanbeltMappings().done())

class BuildLog(tables: Tables, private val random: Random) {
    private val builds = tables<BuildId, Build>(TableName.of("builds"))

    fun latest() = builds.page(order = Newest, limit = 5).items

    fun record(status: BuildStatus, commit: Commit) = builds.insert(Build(BuildId.random(random), status, commit))
}

// region feature
data object Ci

data class BuildPosted(val status: String, val commit: String)

class BuildsFeature(random: Random) : Feature<BuildLog, Ci>({ tables -> BuildLog(tables, random) }) {
    val latest by state { it.latest() }

    val report by operation { log, _, posted: BuildPosted ->
        val (status, commit) = FieldName.of("status").check<BuildStatus>(posted.status, "A build is passing, failing or running")
            .zip(FieldName.of("commit").check(Commit, posted.commit, "A commit is 7 to 40 hex characters")) { status, commit -> status to commit }
            .orElse { return@operation it }
        log.record(status, commit)
        Changes.of(latest.topic())
    }
}
// endregion feature

fun BuildsWebhook(workspace: Workspace, builds: BuildsFeature, ciToken: String) = routes(
    // region webhook
    "/builds" bind POST to CatchLensFailure().then(ServerFilters.BearerAuth(ciToken)).then(
        workspace.execute(builds.report, { Ci }, Statuses()) { it.json<BuildPosted>() }
    ),
    // endregion webhook
)
