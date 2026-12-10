package content.ecosystem.aether.reference.fanbelt.code.features

import content.ecosystem.aether.reference.fanbelt.code.features.builds.BuildsFeature
import content.ecosystem.aether.reference.fanbelt.code.features.builds.BuildsPage
import content.ecosystem.aether.reference.fanbelt.code.features.builds.BuildsWebhook
import content.ecosystem.aether.reference.fanbelt.code.features.grid.GridFeature
import content.ecosystem.aether.reference.fanbelt.code.features.grid.GridPage
import content.ecosystem.aether.reference.fanbelt.code.features.grid.GridRoutes
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NotesFeature
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NotesPage
import content.ecosystem.aether.reference.fanbelt.code.features.notes.NotesRoutes
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.AnnouncementsFeature
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomPage
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomRoutes
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomsFeature
import content.ecosystem.aether.reference.fanbelt.code.features.rooms.RoomsPage
import content.ecosystem.aether.reference.fanbelt.code.features.status.StatusFeature
import content.ecosystem.aether.reference.fanbelt.code.features.status.StatusPage
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.fanbelt.events.ReportFailures
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.filter.ClientFilters
import org.http4k.filter.PolyFilters
import org.http4k.routing.poly
import org.http4k.template.HandlebarsTemplates

fun App(
    runtime: AppRuntime = AppRuntime(),
    infrastructure: (AppRuntime) -> AppInfra = ::AppInfra,
    ciToken: String = "local-ci",
    statusService: Uri = Uri.of("http://localhost:9090"),
): Node {
    val infra = infrastructure(runtime)
    val grid = GridFeature()
    val builds = BuildsFeature(runtime.random)
    val notes = NotesFeature(runtime.random)
    val announcements = AnnouncementsFeature(notes, runtime.random)
    val rooms = RoomsFeature(announcements, runtime.random)
    val status = StatusFeature(ClientFilters.SetBaseUriFrom(statusService).then(runtime.http), runtime.clock)
    val workspace = Workspace(infra, "/spaces/{space}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    val oneSpace = poly(
        listOf(GridRoutes(workspace, grid), NotesRoutes(workspace, notes), RoomRoutes(workspace, rooms)),
        "/" bind OverviewPage(workspace, renderer),
        "/plan" bind GridPage(workspace, grid, renderer),
        "/builds" bind BuildsPage(workspace, builds, renderer),
        "/status" bind StatusPage(workspace, status, renderer),
        "/notes" bind NotesPage(workspace, notes, renderer),
        "/rooms" bind RoomsPage(workspace, rooms, renderer),
        "/rooms/{room}" bind RoomPage(workspace, rooms, renderer),
    )

    val machines = workspace.routes(poly(BuildsWebhook(workspace, builds, ciToken)))

    val home = poly(EnsureViewer(runtime.random).then(HomeRoutes(workspace, renderer)))

    val app = PolyFilters.ReportTransaction(runtime.events)
        .then(ReportFailures(runtime.events))
        .then(
            poly(
                home,
                machines,
                workspace.routes(identified.then(oneSpace))
            )
        )

    return Node(app, infra, announcements.opened)
}
