package content.ecosystem.aether.reference.fanbelt.recipes

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Hidden
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.TenantId
import java.time.Clock
import java.time.Instant
import java.util.UUID

class UserId private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<UserId>(::UserId)
}

class ReportId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ReportId>(::ReportId)
}

data class Report(override val id: ReportId, val tenant: TenantId) : Identified<ReportId>

class Reports(tables: Tables) {
    private val reports = tables<ReportId, Report>(TableName.of("reports"))

    fun report(id: ReportId) = reports.get(id)
}

// region claims
data class Claims(val subject: UserId, val tenant: TenantId, val scopes: Set<String>, val expires: Instant)
// endregion claims

class ReportsFeature(private val clock: Clock) : Feature<Reports, Claims>({ tables -> Reports(tables) }) {
    // region rule
    val publishableReport by rule { ctx, actor, report: ReportId ->
        ctx.stale(at = actor.expires)
        val found = ctx.domain.report(report)
        when {
            clock.instant() >= actor.expires -> Hidden
            found == null || found.tenant != actor.tenant -> Hidden
            "reports:write" !in actor.scopes -> Denied
            else -> Allowed(found)
        }
    }
    // endregion rule
}
