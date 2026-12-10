package content.ecosystem.connect.concepts.pattern

import org.http4k.core.Request
import org.http4k.core.Response

// region action
interface Action<out R> {
    fun toRequest(): Request
    fun toResult(response: Response): R
}
// endregion action
