package content._sites.ai

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.ai.llm.chat.Chat
import org.http4k.ai.llm.chat.OpenAI
import org.http4k.ai.model.ApiKey
import org.http4k.connect.openai.FakeOpenAI
import org.http4k.connect.openai.OpenAIModels.GPT_6_1_SOL
import org.http4k.core.Status.Companion.SERVICE_UNAVAILABLE
import org.junit.jupiter.api.Test

class SommelierChaosTest {

    private val fakeOpenAI = FakeOpenAI()

    private val sommelier = Sommelier(
        Chat.OpenAI(ApiKey.of("any-key"), fakeOpenAI), GPT_6_1_SOL
    )

    @Test
    fun `falls back when the model is down`() {
        fakeOpenAI.returnStatus(SERVICE_UNAVAILABLE)

        val pairing = sommelier.pairWith("steak")

        assertThat(pairing, equalTo("The house red"))
    }
}
