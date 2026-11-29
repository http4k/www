package content._sites.connect

import dev.forkhandles.result4k.Result
import org.http4k.connect.RemoteFailure
import org.http4k.core.Request
import org.http4k.core.Response

interface APIAction<R> {
    fun toRequest(): Request
    fun toResult(response: Response): Result<R, RemoteFailure>
}
