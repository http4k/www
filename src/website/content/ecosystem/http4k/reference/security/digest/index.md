---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Security: Digest"
linkTitle: "Digest"
aliases:
  - /ecosystem/http4k/reference/digest/
description: Feature overview of the http4k-security-digest module
---


### Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-security-digest")
}
```

### About

Support for integrating with servers secured by Digest authentication; useful for working with legacy
servers or IOT devices that don't typically support TLS.  For completeness, a Digest Provider has also been included for use with servers.

Digest authentication is useful for protecting credentials in transit when traffic isn't encrypted.
Instead of the client transmitting plain-text or encrypted credentials, it sends a hash of the credentials instead; this ensures
a man-in-the-middle can never intercept the credentials, despite the connection being insecure.

Despite being made redundant by TLS, digest authentication has a major disadvantage; it typically requires user credentials
to be accessible by the server.  In most other authentication mechanisms, the server can store a non-reversible hash, which reduces the severity of a database breach.

At it's most basic, the digest authentication flow works like this:

1. Client makes an HTTP call to a server protected by Digest authentication
2. The server responds with an `HTTP 401`, including a `Digest` challenge in the `WWW-Authenticate` header.
This header includes all the information the client needs to correctly generate a credentials `hash`
3. With the user-supplied credentials, the client converts them into `hash` and encodes them as a hexadecimal `digest`,
then transmits them to the server, along with the plaintext `username`
4. With the `username` given by the client, the server looks up the `password` for that user, generates the expected `hash`,
   and compares is to the one supplied by the client.  If they match, it grants the client access to the protected resource


### Choose the hash algorithm

A server names its hash in the `algorithm` field of the challenge. Give the provider `DigestAlgorithm.SHA_256`, as the example below does. MD5 is weak, so use it only for an old client that cannot use SHA-256.

The client uses the algorithm that the challenge names: MD5, SHA-256 or SHA-512/256, each also in its `-sess` form. A challenge with no `algorithm` field means MD5, as RFC 7616 says, so the client then sends an MD5 hash.

### Example Provider 

This example has an integrated username/password store; you will want to come up with your own version, with credentials encrypted at rest.

The server accepts a path parameter, and parrots back the value provided by the client.

{{< kotlin file="example_provider_digest.kt" >}}

### Example Client  

This example integrates with the provider above, sending a request with a value to be parroted back.

{{< kotlin file="example_client_digest.kt" >}}
