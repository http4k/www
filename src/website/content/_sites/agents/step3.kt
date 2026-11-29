package content._sites.agents

import org.http4k.ai.mcp.model.McpEntity
import org.http4k.ai.mcp.protocol.ServerMetaData
import org.http4k.ai.mcp.protocol.Version
import org.http4k.ai.mcp.server.capability.then
import org.http4k.ai.mcp.server.security.OAuthMcpSecurity
import org.http4k.ai.mcp.x402.PaymentCheck
import org.http4k.ai.mcp.x402.X402ToolFilter
import org.http4k.connect.x402.Http
import org.http4k.connect.x402.X402Facilitator
import org.http4k.core.Uri
import org.http4k.routing.mcp
import org.http4k.server.JettyLoom
import org.http4k.server.asServer
import org.http4k.wiretap.LocalTarget
import org.http4k.wiretap.Wiretap

fun main() {
    val facilitator = X402Facilitator.Http(Uri.of("https://x402.example.com"))
    val paid = X402ToolFilter(facilitator) { PaymentCheck.Required(prices) }

    val server = mcp(
        ServerMetaData(McpEntity.of("recipes"), Version.of("1.0.0")),
        OAuthMcpSecurity(authServer, resource) { it == "my_oauth_token" },
        paid.then(findRecipe)
    )

    Wiretap(LocalTarget.poly { server }).asServer(JettyLoom(8080)).start()
}
