---
draft: true
title: "GHSA-mfxh-c429-qqjg: Webhook HmacSha256 signed a decoded copy of the body, so changed invalid UTF-8 bytes kept a valid signature"
description: HmacSha256 computed the webhook signature over the body after it was decoded as text, so two bodies that differed only in invalid UTF-8 bytes had the same signature.
severity: LOW
GHSA: GHSA-mfxh-c429-qqjg
advisory: https://github.com/http4k/http4k/security/advisories/GHSA-mfxh-c429-qqjg
date: 2026-12-18
---

### Description

`HmacSha256.Signer` and `HmacSha256.Verifier` in `http4k-webhook` computed the HMAC over the body after it was decoded as text, not over the body bytes.
Decoding changes every invalid UTF-8 sequence to the same replacement character (U+FFFD), so two bodies that differed only in invalid UTF-8 sequences had the
same signature.

An attacker on the network path who captured a signed webhook could change those bytes, and `ServerFilters.VerifyWebhookSignature` still accepted the request.
The attack works only when the signed body contains invalid UTF-8, and the attacker can change only the bytes that decode to U+FFFD. Bodies that are valid UTF-8
are unaffected.

The fix makes `HmacSha256` sign and verify the exact bytes of the webhook body. A body that is valid UTF-8 has the same signature as before, so senders and
receivers on different versions still interoperate.

### Affected http4k modules & versions

- `http4k-webhook`
    - 5.12.2.0 to 6.69.0.0-ee

### Mitigation

Users of affected versions should upgrade to the corresponding fixed version as below. http4k EE subscribers can access the fixed LTS versions through the
dedicated http4k Maven instance. For more details about the http4k EE LTS versions, please contact [http4k enterprise support](mailto:enterprise@http4k.org).

| Version        | Fixed Version | Availability                                  |
|----------------|---------------|-----------------------------------------------|
| <= 6.69.0.0-ee | 6.70.0.0-ee   | Community & [Enterprise Support](/enterprise) |

For deployments that cannot upgrade immediately, reject webhook bodies that are not valid UTF-8 before the signature is verified:

```kotlin
val RejectInvalidUtf8Body = Filter { next ->
    { request ->
        val decoded = runCatching {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(request.body.payload.duplicate())
        }
        if (decoded.isSuccess) next(request) else Response(BAD_REQUEST)
    }
}

val app = RejectInvalidUtf8Body
    .then(ServerFilters.VerifyWebhookSignature(HmacSha256.Verifier(secret)))
    .then(handler)
```

The receiver then rejects webhooks whose body is not valid UTF-8, such as binary payloads.

### Resolution timeline

| Date/time (UTC)  | Notes                                                                                                                      |
|------------------|----------------------------------------------------------------------------------------------------------------------------|
| 17/12/2026 hh:mm | Reported privately via GitHub Security Advisories by [adityasunny06help-coder](https://github.com/adityasunny06help-coder) |
| 17/12/2026 20:01 | Fix committed (commit `988c214786`)                                                                                        |
| 17/12/2026 20:50 | Fix released in http4k v6.70.0.0-ee                                                                                        |
| 21/12/2026 10:18 | Public disclosure                                                                                                          |
