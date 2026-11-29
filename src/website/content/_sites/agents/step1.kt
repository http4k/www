package content._sites.agents

import org.http4k.ai.a2a.model.AgentCapabilities
import org.http4k.ai.a2a.model.AgentCard
import org.http4k.ai.a2a.model.AgentSkill
import org.http4k.ai.a2a.model.SkillId
import org.http4k.ai.a2a.model.Version
import org.http4k.ai.mcp.ToolResponse.Ok
import org.http4k.ai.mcp.model.Content
import org.http4k.ai.mcp.model.Tool
import org.http4k.ai.mcp.model.string
import org.http4k.routing.bind

val ingredient = Tool.Arg.string().required("ingredient")

val findRecipe = Tool("find_recipe", "Finds recipes", ingredient) bind {
    Ok(listOf(Content.Text("3 recipes with ${ingredient(it)}")))
}

val chefAgent = AgentCard(
    name = "Chef",
    version = Version.of("1.0.0"),
    description = "Plans your meals",
    capabilities = AgentCapabilities(streaming = true),
    skills = listOf(AgentSkill(SkillId.of("plan"), "Plan", "Plans meals"))
)
