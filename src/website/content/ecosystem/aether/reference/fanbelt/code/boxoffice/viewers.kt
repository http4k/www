package content.ecosystem.aether.reference.fanbelt.code.boxoffice

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ViewerId
import java.util.UUID

fun viewerNamed(name: String) = ViewerId.of(UUID.nameUUIDFromBytes(name.toByteArray()))
