package content._sites.agents

import org.http4k.ai.a2a.client.HttpA2AClient
import org.http4k.ai.a2a.model.A2ARole.ROLE_USER
import org.http4k.ai.a2a.model.Message
import org.http4k.ai.a2a.model.MessageId
import org.http4k.ai.a2a.model.Part.Text
import org.http4k.client.JavaHttpClient
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.filter.ClientFilters
import org.http4k.filter.X402PaymentRequired

val payingHttp = ClientFilters.X402PaymentRequired(wallet)
    .then(JavaHttpClient())

val chef = HttpA2AClient(Uri.of("https://chef.example.com"), payingHttp)

val plan = chef.message(
    Message(MessageId.random(), ROLE_USER, listOf(Text("Plan dinner")))
)
