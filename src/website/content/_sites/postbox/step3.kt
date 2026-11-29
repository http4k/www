package content._sites.postbox

import org.http4k.client.JavaHttpClient
import org.http4k.events.StdOutEvents
import org.http4k.postbox.processing.ScheduledPostboxProcessing

val processing = ScheduledPostboxProcessing(
    transactor,
    JavaHttpClient(),
    events = StdOutEvents
).start()
