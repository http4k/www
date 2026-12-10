package content.ecosystem.ai.reference.langchain

import dev.langchain4j.model.chat.ChatModel
import org.http4k.ai.langchain4j.chat.OpenAiChatLanguageModel
import org.http4k.ai.model.ApiKey
import org.http4k.connect.openai.FakeOpenAI
import org.http4k.connect.openai.Http
import org.http4k.connect.openai.OpenAI

fun chat() {
    // region chat
    val model: ChatModel = OpenAiChatLanguageModel(OpenAI.Http(ApiKey.of("hello"), FakeOpenAI()))
    val chat: String = model.chat("hello kitty")
    // endregion chat
}
