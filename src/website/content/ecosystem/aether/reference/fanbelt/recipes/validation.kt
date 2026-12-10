package content.ecosystem.aether.reference.fanbelt.recipes

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.and
import dev.forkhandles.values.length
import dev.forkhandles.values.notBlank
import org.http4k.core.Method.POST
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.routing.bind
import org.http4k.routing.routes

class TodoTitle private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<TodoTitle, String>(::TodoTitle, (1..200).length and notBlank(), String::trim)
}

fun todoTitle(raw: String, field: FieldName = FieldName.of("title")) = field.check(TodoTitle, raw, "Title can't be blank or longer than 200 characters")

data class TodoSignals(val title: String = "")

class Todos(tables: Tables)

class TodoFeature : Feature<Todos, Unit>({ tables -> Todos(tables) }) {
    // region checkTitle
    val checkTitle by operation { todos, actor, raw: String ->
        todoTitle(raw).orElse { return@operation it }
        Changes.none()
    }
    // endregion checkTitle
}

fun TodoRoutes(workspace: Workspace, todo: TodoFeature) = routes(
    // region route
    "/todos/check" bind POST to workspace.execute(todo.checkTitle) { signals: TodoSignals -> signals.title },
    // endregion route
)
