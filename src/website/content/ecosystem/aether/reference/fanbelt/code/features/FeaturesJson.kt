package content.ecosystem.aether.reference.fanbelt.code.features

import content.ecosystem.aether.reference.fanbelt.code.features.builds.BuildId
import content.ecosystem.aether.reference.fanbelt.code.features.builds.Commit
import content.ecosystem.aether.reference.fanbelt.code.features.grid.CellRef
import content.ecosystem.aether.reference.fanbelt.code.features.grid.CellText
import content.ecosystem.aether.reference.fanbelt.code.features.grid.RowNumber
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NoteId
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NoteText
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.LineId
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.LineText
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomName
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomTitle
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.SeenId
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.http4k.fanbelt.withFanbeltMappings
import org.http4k.format.ConfigurableMoshi
import org.http4k.format.standardConfig
import org.http4k.format.value

object FeaturesJson : ConfigurableMoshi(
    standardConfig(KotlinJsonAdapterFactory())
        .withFanbeltMappings()
        .value(CellRef)
        .value(RowNumber)
        .value(CellText)
        .value(ViewerId)
        .value(BuildId)
        .value(Commit)
        .value(NoteId)
        .value(NoteText)
        .value(RoomName)
        .value(RoomTitle)
        .value(LineId)
        .value(LineText)
        .value(SeenId)
        .done()
)
