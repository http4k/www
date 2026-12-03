package content.ecosystem.connect.reference.amazon.kms

import dev.forkhandles.result4k.valueOrNull
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo
import org.bouncycastle.crypto.digests.SHAKEDigest
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.http4k.aws.AwsCredentials
import org.http4k.connect.amazon.core.model.Region
import org.http4k.connect.amazon.kms.FakeKMS
import org.http4k.connect.amazon.kms.Http
import org.http4k.connect.amazon.kms.KMS
import org.http4k.connect.amazon.kms.createKey
import org.http4k.connect.amazon.kms.getPublicKey
import org.http4k.connect.amazon.kms.sign
import org.http4k.connect.amazon.kms.verify
import org.http4k.connect.amazon.kms.model.KeySpec.Companion.ML_DSA_65
import org.http4k.connect.amazon.kms.model.KeyUsage.Companion.SIGN_VERIFY
import org.http4k.connect.amazon.kms.model.MessageType.Companion.EXTERNAL_MU
import org.http4k.connect.amazon.kms.model.MessageType.Companion.RAW
import org.http4k.connect.amazon.kms.model.SigningAlgorithm.Companion.ML_DSA_SHAKE_256
import org.http4k.connect.model.Base64Blob
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

fun main() {
    val kms = KMS.Http(Region.of("us-east-1"), { AwsCredentials("accessKeyId", "secretKey") }, FakeKMS())

    val keyId = kms.createKey(ML_DSA_65, SIGN_VERIFY).valueOrNull()!!.KeyMetadata.KeyId

    // KMS signs a message of up to 4096 bytes directly
    val token = Base64Blob.encode("a short message")
    val signed = kms.sign(keyId, token, ML_DSA_SHAKE_256, MessageType = RAW).valueOrNull()!!
    println(kms.verify(keyId, token, signed.Signature, ML_DSA_SHAKE_256, RAW).valueOrNull()!!.SignatureValid)

    // for a larger message, compute its 64-byte mu (FIPS 204) locally and ask KMS to sign that
    val publicKey = kms.getPublicKey(keyId).valueOrNull()!!.PublicKey.decodedBytes()
    val largeMessage = ByteArray(10_000) { it.toByte() }

    val mu = Base64Blob.encode(mu(publicKey, largeMessage))
    val signature = kms.sign(keyId, mu, ML_DSA_SHAKE_256, MessageType = EXTERNAL_MU).valueOrNull()!!.Signature

    // the result is a normal ML-DSA signature over the whole message
    println(verifyLocally(publicKey, largeMessage, signature.decodedBytes()))
}

// mu = SHAKE256(SHAKE256(pk, 64) || 0x00 || 0x00 || message, 64): pure ML-DSA with an empty context
private fun mu(publicKeyInfo: ByteArray, message: ByteArray): ByteArray {
    val rawPublicKey = SubjectPublicKeyInfo.getInstance(publicKeyInfo).publicKeyData.bytes
    return shake256(shake256(rawPublicKey) + byteArrayOf(0, 0) + message)
}

private fun shake256(input: ByteArray) = ByteArray(64).also {
    SHAKEDigest(256).apply { update(input, 0, input.size) }.doFinal(it, 0, it.size)
}

private fun verifyLocally(publicKeyInfo: ByteArray, message: ByteArray, signature: ByteArray): Boolean {
    val provider = BouncyCastleProvider()
    val key = KeyFactory.getInstance("ML-DSA", provider).generatePublic(X509EncodedKeySpec(publicKeyInfo))
    return Signature.getInstance("ML-DSA", provider).run {
        initVerify(key)
        update(message)
        verify(signature)
    }
}
