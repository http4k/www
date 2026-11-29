package content._sites.a2a

import org.http4k.ai.a2a.client.HttpA2AClient
import org.http4k.ai.a2a.model.A2ARole.ROLE_USER
import org.http4k.ai.a2a.model.Message
import org.http4k.ai.a2a.model.MessageId
import org.http4k.ai.a2a.model.Part.Text
import org.http4k.core.Uri

val client = HttpA2AClient(Uri.of("https://recipes.example.com"))

val card = client.agentCard()

val reply = client.message(
    Message(MessageId.random(), ROLE_USER, listOf(Text("Find pasta recipes")))
)
