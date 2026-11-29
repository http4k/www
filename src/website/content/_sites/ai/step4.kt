package content._sites.ai

import org.http4k.ai.llm.chat.AnthropicAI
import org.http4k.ai.llm.chat.Chat
import org.http4k.ai.model.ApiKey
import org.http4k.client.JavaHttpClient
import org.http4k.connect.anthropic.AnthropicModels.Claude_Sonnet_5_5
import org.http4k.core.then
import org.http4k.filter.ClientFilters
import org.http4k.filter.OpenTelemetryTracing

val sommelier = Sommelier(
    Chat.AnthropicAI(
        ApiKey.of(System.getenv("ANTHROPIC_API_KEY")),
        ClientFilters.OpenTelemetryTracing().then(JavaHttpClient())
    ),
    Claude_Sonnet_5_5
)
