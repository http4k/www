package content.ecosystem.http4k.reference.validation

import dev.forkhandles.values.Constraint
import org.http4k.core.Body
import org.http4k.core.HttpHandler
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.UNSUPPORTED_MEDIA_TYPE
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.filter.CatchValidationFailure
import org.http4k.filter.ServerFilters
import org.http4k.format.Jackson.auto
import org.http4k.lens.ProblemDetails
import org.http4k.lens.ProblemRenderer

fun defaultRendering(handler: HttpHandler) {
    // region default
    val app = ServerFilters.CatchValidationFailure().then(handler)
    // endregion default
}

fun customRendering(handler: HttpHandler) =
    // region custom
    ServerFilters.CatchValidationFailure(
        statusFor = { if (it.constraint == Constraint.Unsupported) UNSUPPORTED_MEDIA_TYPE else BAD_REQUEST },
        renderer = ProblemRenderer.Rfc9457(Body.auto<ProblemDetails>().toLens(), type = Uri.of("https://api.example.com/problems/validation-error"))
    ).then(handler)
    // endregion custom
