package content.howto.use_client_caching

import org.http4k.client.JavaHttpClient
import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.NOT_MODIFIED
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.ClientCacheFilters
import java.time.Clock
import java.util.concurrent.atomic.AtomicInteger

fun wrap() {
    // region wrap
    val client = ClientCacheFilters().then(JavaHttpClient())
    // endregion wrap
}

fun fresh(clock: Clock) {
    // region fresh
    val hits = AtomicInteger()
    val server: HttpHandler = {
        hits.incrementAndGet()
        Response(OK).body("hello").header("Cache-Control", "public, max-age=3600")
    }
    val client = ClientCacheFilters(clock = clock).then(server)

    client(Request(GET, "http://host/hello"))      // 1 network call, body "hello"
    // advance the clock by 10 minutes
    client(Request(GET, "http://host/hello"))      // served from cache, still 1 network call
    // endregion fresh
}

fun noStore(client: HttpHandler) {
    // region no-store
    client(Request(GET, "http://host/secret"))
    client(Request(GET, "http://host/secret"))   // hits the network again
    // endregion no-store
}

fun conditional(client: HttpHandler) {
    // region conditional
    client(Request(GET, "http://host/versioned-content"))  // 200, cached
    client(Request(GET, "http://host/versioned-content"))  // conditional request -> 304 -> cached body
    // endregion conditional
}

fun revalidate(clock: Clock) {
    // region revalidate
    var hits = 0
    val server: HttpHandler = { req ->
        hits++
        if (req.header("If-None-Match") == "\"abc\"") {
            Response(NOT_MODIFIED).header("ETag", "\"abc\"").header("Cache-Control", "public, max-age=600")
        } else {
            Response(OK).body("hello").header("ETag", "\"abc\"").header("Cache-Control", "public, max-age=5")
        }
    }
    val client = ClientCacheFilters(clock = clock).then(server)

    client(Request(GET, "http://host/resource"))  // 200, body "hello", hits = 1
    // advance past the 5s max-age
    client(Request(GET, "http://host/resource"))  // 304 -> cached body "hello", hits = 2
    client(Request(GET, "http://host/resource"))  // fresh again, hits = 2
    // endregion revalidate
}

fun vary(client: HttpHandler) {
    // region vary
    client(Request(GET, "http://host/page").header("Accept-Language", "fr"))  // cached for fr
    client(Request(GET, "http://host/page").header("Accept-Language", "fr"))  // cache hit
    client(Request(GET, "http://host/page").header("Accept-Language", "en"))  // miss -> network
    // endregion vary
}

fun onlyIfCached(client: HttpHandler) {
    // region only-if-cached
    client(Request(GET, "http://host/page").header("Cache-Control", "only-if-cached"))
    // -> cached copy if present, otherwise 504 Gateway Timeout (no network call)
    // endregion only-if-cached
}

fun invalidate(client: HttpHandler) {
    // region invalidate
    client(Request(GET, "http://host/thing"))    // cached
    client(Request(POST, "http://host/thing"))   // invalidates the entry
    client(Request(GET, "http://host/thing"))    // re-fetched, not served from cache
    // endregion invalidate
}
