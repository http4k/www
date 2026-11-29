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

val authServer = Uri.of("https://oauth-server")
val mcpResource = Uri.of("https://mcp-server/mcp")

fun loadFromFileSystem(): ToolCapability = TODO()
fun searchWebsite(): ToolCapability = TODO()
