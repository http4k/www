package content._sites.ai

import dev.forkhandles.result4k.map
import dev.forkhandles.result4k.valueOrNull
import org.http4k.ai.llm.chat.Chat
import org.http4k.ai.llm.chat.ChatRequest
import org.http4k.ai.llm.model.Content.Text
import org.http4k.ai.llm.model.ModelParams
import org.http4k.ai.model.ModelName

class Sommelier(
    private val llm: Chat,
    private val model: ModelName
) {
    fun pairWith(dish: String) =
        llm(ChatRequest("Pair a wine with $dish", ModelParams(model)))
            .map { it.message.contents.filterIsInstance<Text>() }
            .map { texts -> texts.joinToString { it.text } }
            .valueOrNull() ?: "The house red"
}
