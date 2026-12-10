package content.ecosystem.ai.concepts.models

import dev.forkhandles.result4k.Result4k
import org.http4k.ai.llm.LLMError
import org.http4k.ai.llm.chat.ChatRequest
import org.http4k.ai.llm.chat.ChatResponse
import org.http4k.ai.llm.decide.DecideRequest
import org.http4k.ai.llm.decide.DecideResponse
import org.http4k.ai.llm.image.ImageRequest
import org.http4k.ai.llm.image.ImageResponse

// region chat
fun interface Chat {
    operator fun invoke(request: ChatRequest): LLMResult<ChatResponse>
}
// endregion chat

// region streaming-chat
fun interface StreamingChat {
    operator fun invoke(request: ChatRequest): LLMResult<Sequence<ChatResponse>>
}
// endregion streaming-chat

// region image-generation
fun interface ImageGeneration {
    operator fun invoke(request: ImageRequest): LLMResult<ImageResponse>
}
// endregion image-generation

// region decide
fun interface Decide {
    operator fun invoke(request: DecideRequest): LLMResult<DecideResponse>
}
// endregion decide

// region result
typealias LLMResult<T> = Result4k<T, LLMError>
// endregion result
