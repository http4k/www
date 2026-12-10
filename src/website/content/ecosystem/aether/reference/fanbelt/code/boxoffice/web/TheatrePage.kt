package content.ecosystem.aether.reference.fanbelt.code.boxoffice.web

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.feature.BoxOfficeFeature
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.ShowsView
import content.ecosystem.aether.reference.fanbelt.code.boxoffice.view.TheatrePageView
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.template.TemplateRenderer

// region theatrePage
fun TheatrePage(workspace: Workspace, boxOffice: BoxOfficeFeature, renderer: TemplateRenderer): Page {
    // region shows
    val shows = Region("shows", renderer, boxOffice.shows) { shows -> ShowsView(shows) }
    // endregion shows

    val layout = Layout(listOf(shows), renderer) { shell -> TheatrePageView(shell) }
    return Page(workspace, layout, Viewing(asFan, boxOffice.fan))
}
// endregion theatrePage
