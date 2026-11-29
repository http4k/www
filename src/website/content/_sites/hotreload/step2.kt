package content._sites.hotreload

import org.http4k.hotreload.HotReloadServer
import org.http4k.hotreload.ProjectCompilingPathWatcher

fun main() {
    HotReloadServer.http<ExampleHttpApp>(
        watcher = ProjectCompilingPathWatcher()
    ).start()
}
