package content.ecosystem.connect.reference.amazon.kms

import dev.forkhandles.result4k.valueOrNull
import org.http4k.aws.AwsCredentials
import org.http4k.connect.amazon.core.model.Region
import org.http4k.connect.amazon.kms.FakeKMS
import org.http4k.connect.amazon.kms.Http
import org.http4k.connect.amazon.kms.KMS
import org.http4k.connect.amazon.kms.createKey
import org.http4k.connect.amazon.kms.decapsulate
import org.http4k.connect.amazon.kms.encapsulate
import org.http4k.connect.amazon.kms.model.EncapsulationAlgorithm.Companion.ML_KEM
import org.http4k.connect.amazon.kms.model.KeySpec.Companion.ML_KEM_768
import org.http4k.connect.amazon.kms.model.KeyUsage.Companion.ENCAPSULATE_DECAPSULATE

fun main() {
    val kms = KMS.Http(Region.of("us-east-1"), { AwsCredentials("accessKeyId", "secretKey") }, FakeKMS())

    val keyId = kms.createKey(ML_KEM_768, ENCAPSULATE_DECAPSULATE).valueOrNull()!!.KeyMetadata.KeyId

    // encapsulating gives a shared secret, and a ciphertext to send to the key's owner
    val encapsulated = kms.encapsulate(keyId, ML_KEM).valueOrNull()!!

    // decapsulating the ciphertext gives the same shared secret
    val decapsulated = kms.decapsulate(keyId, encapsulated.SharedSecretCiphertextBlob, ML_KEM).valueOrNull()!!

    println(decapsulated.SharedSecret == encapsulated.SharedSecret)
}
