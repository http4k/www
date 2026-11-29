package content._sites.webauthn

import org.http4k.connect.model.Base64UriBlob
import org.http4k.core.Uri
import org.http4k.lens.RequestKey
import org.http4k.security.passkeys.Passkeys
import org.http4k.security.passkeys.model.PasskeyUser
import org.http4k.security.passkeys.model.RelyingParty
import org.http4k.security.passkeys.randomHandle
import org.http4k.security.passkeys.testing.InMemoryPasskeyPersistence
import org.http4k.security.passkeys.testing.InsecureCookieBasedPrincipals
import org.http4k.security.passkeys.webauthn4j.WebAuthn4jPasskeyVerifier

val passkeys = Passkeys.passwordless(
    RelyingParty("http4k", "http4k", Uri.of("https://http4k.org")),
    WebAuthn4jPasskeyVerifier(),
    InMemoryPasskeyPersistence(),
    InsecureCookieBasedPrincipals("acme", RequestKey.required("handle")),
    user = { PasskeyUser(Base64UriBlob.randomHandle(), "alice", "Alice") }
)
