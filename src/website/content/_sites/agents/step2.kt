package content._sites.agents

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import dev.forkhandles.result4k.onFailure
import org.http4k.ai.mcp.ToolRequest
import org.http4k.ai.mcp.ToolResponse.Ok
import org.http4k.ai.mcp.model.Content.Text
import org.http4k.ai.mcp.model.McpEntity
import org.http4k.ai.mcp.protocol.ServerMetaData
import org.http4k.ai.mcp.protocol.Version
import org.http4k.ai.mcp.server.security.NoMcpSecurity
import org.http4k.ai.mcp.testing.testMcpClient
import org.http4k.ai.model.ToolName
import org.http4k.lens.with
import org.http4k.routing.mcp
import org.http4k.wiretap.junit.Intercept
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(Intercept::class)
class RecipeToolTest {
    private val client = mcp(
        ServerMetaData(McpEntity.of("recipes"), Version.of("1.0.0")),
        NoMcpSecurity,
        findRecipe
    ).testMcpClient().apply { start() }

    @Test
    fun `finds recipes`() {
        val result = client.tools().call(
            ToolName.of("find_recipe"),
            ToolRequest().with(ingredient of "pasta")
        ).onFailure { error("call failed") } as Ok

        val text = (result.content?.first() as Text).text
        assertThat(text, equalTo("3 recipes with pasta"))
    }
}
