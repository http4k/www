// fold
package content.tutorial.building_with_fanbelt.part5

// unfold
import org.http4k.core.Filter
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.SEE_OTHER
import org.http4k.core.cookie.Cookie
import org.http4k.core.cookie.cookie
import org.http4k.lens.location
import java.util.UUID

// region fans
fun fan(request: Request) = FanId.parse(request.cookie("fan")!!.value)

val EnsureFan = Filter { next ->
    { request ->
        if (request.cookie("fan") != null) next(request)
        else Response(SEE_OTHER).location(request.uri).cookie(fanCookie(FanId.of(UUID.randomUUID())))
    }
}

fun fanCookie(fan: FanId) = Cookie("fan", fan.toString(), path = "/", httpOnly = true)
// endregion fans
