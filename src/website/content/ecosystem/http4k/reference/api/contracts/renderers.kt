package content.ecosystem.http4k.reference.contracts

import org.http4k.contract.openapi.ApiInfo
import org.http4k.contract.openapi.v3.OpenApi3
import org.http4k.format.Argo
import org.http4k.format.Jackson

fun argoRenderer() =
    // region argo
    OpenApi3(ApiInfo("title", "1.2", "module description"), Argo)
    // endregion argo

fun jacksonRenderer() =
    // region jackson
    OpenApi3(ApiInfo("title", "1.2", "module description"), Jackson)
    // endregion jackson
