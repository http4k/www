package content.howto.secure_a_fanbelt_app

import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.PolyHandler
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Status.Companion.SEE_OTHER
import org.http4k.core.Uri
import org.http4k.core.appendToPath
import org.http4k.core.cookie.cookie
import org.http4k.core.then
import org.http4k.fanbelt.auth.Authenticated
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.PageShell
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.fanbelt.tenancy.read
import org.http4k.lens.Path
import org.http4k.lens.RequestKey
import org.http4k.lens.location
import org.http4k.lens.value
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.routes
import org.http4k.template.TemplateRenderer
import org.http4k.template.ViewModel

fun interface Sessions {
    fun viewer(token: String): ViewerId?
}

// region auth
val principal = RequestKey.required<ViewerId>("viewer")

fun signedIn(sessions: Sessions) = Authenticated(principal, onRefused = { Response(SEE_OTHER).location(Uri.of("/sign-in")) }) { request ->
    request.cookie("session")?.value?.let(sessions::viewer)
}
// endregion auth

val listName = Path.value(ListName).of("list")

data class ListSignals(val todo: String = "")

data class TodosView(val todos: List<String>) : ViewModel

data class ListPageView(val shell: PageShell, val title: String) : ViewModel

fun ListPage(workspace: Workspace, lists: ListsFeature, renderer: TemplateRenderer): Page {
    val todos = Region("todos", renderer, listName, lists.todos) { todos, _ -> TodosView(todos.map { it.text.value }) }
    return Page(
        workspace,
        Layout(listOf(todos), renderer, signals = ListSignals()) { shell, (_, _, list) -> ListPageView(shell, list.title.value) },
        // region viewing
        Viewing(principal, listName, lists.visibleList, { workspace.uri(it).appendToPath("lists") }),
        // endregion viewing
    )
}

fun ListRoutes(workspace: Workspace, lists: ListsFeature) = routes(
    // region add
    "/lists/{list}/todos" bind POST to workspace.execute(lists.add, principal, listName, reset = setOf(ListSignals::todo)) { signals: ListSignals, list -> Added(list, signals.todo) },
    // endregion add
    // region csv
    "/lists/{list}/todos.csv" bind GET to workspace.read(lists.listTodos, principal, listName) { todos, _ ->
        Response(OK).header("content-type", "text/csv").body(todos.joinToString("") { "${it.text}\n" })
    },
    // endregion csv
)

fun TeamApp(workspace: Workspace, lists: ListsFeature, renderer: TemplateRenderer, sessions: Sessions, machines: PolyHandler): PolyHandler {
    // region mount
    val oneTeam = poly(
        listOf(ListRoutes(workspace, lists)),
        "/lists/{list}" bind ListPage(workspace, lists, renderer),
    )

    return poly(workspace.routes(machines), workspace.routes(signedIn(sessions).then(oneTeam)))
    // endregion mount
}
