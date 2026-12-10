package content.howto.build_live_ui_with_fanbelt

import org.http4k.core.Method.POST
import org.http4k.core.Uri
import org.http4k.fanbelt.input.GoTo
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.carry
import org.http4k.fanbelt.tenancy.execute
import org.http4k.lens.Path
import org.http4k.lens.Query
import org.http4k.lens.RequestKey
import org.http4k.lens.value
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

private const val PAGE = 20

val viewer = RequestKey.required<ViewerId>("viewer")

val todoId = Path.value(TodoId).of("todo")

// region show
val show = Query.value(Shown).defaulted("show", Shown.of(PAGE))
// endregion show

data class TodoSignals(val title: String = "")

data class TodosView(val titles: List<String>, val more: Int?) : ViewModel

data class TodosPageView(val shell: PageShell) : ViewModel

fun TodosPage(workspace: Workspace, todos: TodoFeature, renderer: TemplateRenderer): Page {
    // region newest
    val newest = Region("todos", renderer, { show(it) }, todos.newest) { window, shown ->
        TodosView(window.todos.map { it.title.value }, if (window.more) shown.value + PAGE else null)
    }
    // endregion newest
    // region viewing
    return Page(workspace, Layout(listOf(newest), renderer, signals = TodoSignals()) { shell -> TodosPageView(shell) }, Viewing(viewer, todos.arrive))
    // endregion viewing
}

fun TodoRoutes(workspace: Workspace, todos: TodoFeature) = routes(
    // region add
    "/todos" bind POST to workspace.execute(todos.add, viewer, feedback = GoTo { Uri.of("todos/$it") }) { signals: TodoSignals -> signals.title },
    // endregion add
    // region check
    "/todos/check" bind POST to workspace.execute(todos.checkTitle, viewer) { signals: TodoSignals -> signals.title },
    // endregion check
    // region editing
    "/editing/{todo}" bind POST to workspace.carry(todos.editing, viewer) { todoId(it) },
    // endregion editing
)
