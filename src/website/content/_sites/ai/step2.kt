package content._sites.ai

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.ai.llm.chat.Chat
import org.http4k.ai.llm.chat.OpenAI
import org.http4k.ai.model.ApiKey
import org.http4k.connect.openai.ChatCompletionGenerator
import org.http4k.connect.openai.Echo
import org.http4k.connect.openai.FakeOpenAI
import org.http4k.connect.openai.OpenAIModels.GPT_6_1_SOL
import org.junit.jupiter.api.Test

class SommelierTest {

    private val fakeOpenAI = FakeOpenAI(
        completionGenerators = mapOf(
            GPT_6_1_SOL to ChatCompletionGenerator.Echo
        )
    )

    private val sommelier = Sommelier(
        Chat.OpenAI(ApiKey.of("any-key"), fakeOpenAI), GPT_6_1_SOL
    )

    @Test
    fun `asks the model for a pairing`() {
        val pairing = sommelier.pairWith("steak")

        assertThat(pairing, equalTo("Pair a wine with steak"))
    }
}
