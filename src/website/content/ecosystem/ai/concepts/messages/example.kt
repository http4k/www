package content.ecosystem.ai.concepts.messages

import org.http4k.ai.llm.model.Content.Image.DetailLevel
import org.http4k.ai.llm.tools.ToolRequest
import org.http4k.ai.model.RequestId
import org.http4k.ai.model.ToolName
import org.http4k.connect.model.Base64Blob
import org.http4k.connect.model.MimeType
import org.http4k.core.Uri

// region message
sealed class Message {
    // Instructions and context for the AI
    data class System(val text: String) : Message()

    // Human input with multimodal content
    data class User(val contents: List<Content>) : Message()

    // AI responses with optional tool requests
    data class Assistant(val contents: List<Content>, val toolRequests: List<ToolRequest>) : Message()

    // Results from tool executions
    data class ToolResult(val id: RequestId, val tool: ToolName, val text: String) : Message()

    // Extensible for provider-specific needs
    data class Custom(val attributes: Map<String, Any>) : Message()
}
// endregion message

// region content
sealed class Content {
    data class Text(val text: String) : Content()
    data class Image(val image: Resource, val detail: DetailLevel) : Content()
    data class Audio(val resource: Resource) : Content()
    data class Video(val resource: Resource) : Content()
    data class PDF(val resource: Resource) : Content()
    data class Custom(val resource: Resource) : Content()
}
// endregion content

// region resource
sealed class Resource {
    data class Ref(val uri: Uri, val mimeType: MimeType?) : Resource()
    data class Binary(val content: Base64Blob, val mimeType: MimeType?) : Resource()
}
// endregion resource
