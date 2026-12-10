package content.ecosystem.pro.reference.a2a

import org.http4k.ai.a2a.model.MessageRequest
import org.http4k.ai.a2a.model.MessageResponse

// region handler
typealias MessageHandler = (MessageRequest) -> MessageResponse
// endregion handler
