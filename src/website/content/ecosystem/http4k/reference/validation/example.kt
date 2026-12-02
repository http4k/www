package content.ecosystem.http4k.reference.validation

import dev.forkhandles.values.allOf
import dev.forkhandles.values.email
import dev.forkhandles.values.min
import dev.forkhandles.values.notBlank
import dev.forkhandles.values.validated
import org.http4k.core.Body
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.CatchValidationFailure
import org.http4k.filter.ServerFilters
import org.http4k.format.Jackson.auto
import org.http4k.lens.Path
import org.http4k.lens.Query
import org.http4k.lens.int
import org.http4k.lens.validated
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.server.SunHttp
import org.http4k.server.asServer

data class CreateUser(val name: String, val email: String, val age: Int)

fun main() {
    val id = Path.int().of("id").validated(min(1))
    val emailQuery = Query.required("email").validated(email())
    val createUser = Body.auto<CreateUser>().toLens().validated(
        allOf(
            CreateUser::name validated notBlank(),
            CreateUser::email validated email(),
            CreateUser::age validated min(18)
        )
    )

    val routes = routes(
        "/users/{id}" bind GET to { request -> Response(OK).body("user ${id(request)}") },
        "/search" bind GET to { request -> Response(OK).body("searching for ${emailQuery(request)}") },
        "/users" bind POST to { request -> Response(OK).body("created ${createUser(request).name}") }
    )

    ServerFilters.CatchValidationFailure()
        .then(routes)
        .asServer(SunHttp(8000))
        .start()
        .block()
}
