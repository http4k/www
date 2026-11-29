package content._sites.mcp

import org.http4k.ai.mcp.ToolRequest
import org.http4k.ai.mcp.ToolResponse
import org.http4k.ai.mcp.model.McpEntity
import org.http4k.ai.mcp.model.Tool
import org.http4k.ai.mcp.model.string
import org.http4k.ai.mcp.protocol.ServerMetaData
import org.http4k.ai.mcp.protocol.Version
import org.http4k.ai.mcp.server.capability.ToolCapability
import org.http4k.ai.mcp.server.security.OAuthMcpSecurity
import org.http4k.ai.mcp.util.McpJson.auto
import org.http4k.core.Uri
import org.http4k.lens.with
import org.http4k.routing.bind
import org.http4k.routing.mcp
import org.http4k.server.JettyLoom
import org.http4k.server.asServer

fun main() {
    val mcpServer = mcp(
        ServerMetaData(McpEntity.of("weather"), Version.of("1.0.0")),
        OAuthMcpSecurity(authServer, mcpResource) { it == "my_oauth_token" },
        liveWeatherTool(),
        loadFromFileSystem(),
        searchWebsite()
    )

    mcpServer.asServer(JettyLoom(3002)).start()
}
