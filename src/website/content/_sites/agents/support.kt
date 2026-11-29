package content._sites.agents

import dev.forkhandles.result4k.Success
import org.http4k.connect.x402.X402Signer
import org.http4k.connect.x402.model.AssetAddress
import org.http4k.connect.x402.model.PaymentAmount
import org.http4k.connect.x402.model.PaymentNetwork
import org.http4k.connect.x402.model.PaymentPayload
import org.http4k.connect.x402.model.PaymentRequirements
import org.http4k.connect.x402.model.PaymentScheme
import org.http4k.connect.x402.model.WalletAddress
import org.http4k.core.Uri

val authServer = Uri.of("https://auth.example.com")
val resource = Uri.of("https://recipes.example.com/mcp")

val prices = listOf(
    PaymentRequirements(
        scheme = PaymentScheme.of("exact"),
        network = PaymentNetwork.of("base-sepolia"),
        asset = AssetAddress.of("0xUSDC"),
        amount = PaymentAmount.of("100"),
        payTo = WalletAddress.of("0xmerchant"),
        maxTimeoutSeconds = 30
    )
)

val wallet = X402Signer { reqs ->
    Success(
        PaymentPayload(
            x402Version = 2,
            scheme = reqs.first().scheme,
            network = reqs.first().network,
            payload = mapOf("signature" to "0xsigned"),
            resource = "https://chef.example.com",
            description = "Meal planning"
        )
    )
}
