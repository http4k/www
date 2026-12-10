package content.howto.observe_a_fanbelt_app

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.and
import dev.forkhandles.values.length
import dev.forkhandles.values.notBlank
import dev.forkhandles.values.parseOrNull
import dev.forkhandles.values.random
import org.http4k.core.Method.POST
import org.http4k.core.cookie.cookie
import org.http4k.core.then
import org.http4k.fanbelt.auth.Authenticated
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Rejected
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.template.HandlebarsTemplates
import org.http4k.template.ViewModel
import java.util.Random
import java.util.UUID

class TodoId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<TodoId>(::TodoId)
}

class TodoTitle private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<TodoTitle, String>(::TodoTitle, (1..200).length and notBlank(), String::trim)
}

data class Todo(override val id: TodoId, val title: TodoTitle, val by: ViewerId) : Identified<TodoId>

class Todos(tables: Tables, private val random: Random) {
    private val todos = tables<TodoId, Todo>(TableName.of("todos"))

    fun all() = todos.page().items

    fun add(title: TodoTitle, by: ViewerId) = todos.insert(Todo(TodoId.random(random), title, by))
}

private val titleField = FieldName.of("title")

class TodoFeature(random: Random) : Feature<Todos, ViewerId>({ tables -> Todos(tables, random) }) {
    val todos by state { it.all() }

    val mine by derived { ctx, viewer: ViewerId -> ctx.read(todos).filter { it.by == viewer } }

    val add by operation { todos, viewer, raw: String ->
        val title = titleField.check(TodoTitle, raw, "Title can't be blank").orElse { return@operation it }
        if (todos.all().any { it.title == title }) return@operation Rejected(titleField, "$title is already on the list")
        todos.add(title, viewer)
        Changes.of(this.todos.topic())
    }
}

data class TodoSignals(val title: String = "")

data class TodosView(val titles: List<String>) : ViewModel

data class MineView(val count: Int) : ViewModel

data class TodosPageView(val shell: PageShell) : ViewModel

fun TodoApp(infra: AppInfra): Node {
    val todos = TodoFeature(infra.runtime.random)
    val workspace = Workspace(infra, "/teams/{team}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    val all = Region("todos", renderer, todos.todos) { list -> TodosView(list.map { it.title.value }) }
    val mine = Region("mine", renderer, { principal(it) }, todos.mine) { list, _ -> MineView(list.size) }
    val page = Page(workspace, Layout(listOf(all, mine), renderer, signals = TodoSignals()) { shell -> TodosPageView(shell) }, Viewing(principal))

    val signedIn = Authenticated(principal) { request -> request.cookie("viewer")?.value?.let { ViewerId.parseOrNull(it) } }
    val team = poly(
        listOf(routes("/todos" bind POST to workspace.execute(todos.add, principal, reset = setOf(TodoSignals::title)) { signals: TodoSignals -> signals.title })),
        "/" bind page,
    )
    return Node(workspace.routes(signedIn.then(team)), infra)
}
