---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: Validation
description: Feature overview of the http4k-validation module
---

### Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-validation")

    // for the JSON body example (any auto-marshalling format module works):
    implementation("org.http4k:http4k-format-jackson")
}
```

### About

Composable, message-carrying request validation for http4k, built on top of
[values4k](https://github.com/fork-handles/forkhandles/tree/trunk/values4k).

values4k supplies the validation primitives: the `Validator<T>` type, the constraint functions
(`email()`, `min()`, `notBlank()`, ...) and the combinators (`and`, `or`, `allOf`). http4k-validation
wires them into http4k lenses and renders the results as HTTP responses.

### Validating lenses

Attach a `Validator` to any lens with `validated()`. A constraint violation throws a `LensFailure`
carrying the `Problem`. The lens's own failures do the same: a missing required value becomes
`Missing`, a parse failure becomes `Invalid`, and an unacceptable content type becomes `Unsupported`.

Compose validators onto an object's fields with `allOf` and the `validated` infix.

### Rendering failures

Handle every failure with one filter:

```kotlin
val app = ServerFilters.CatchValidationFailure().then(handler)
```

By default `Unsupported` maps to `415`, everything else to `400`, and the response body is the joined
messages (`ProblemRenderer.Text`). Override either:

```kotlin
ServerFilters.CatchValidationFailure(
    statusFor = { if (it.constraint == Constraint.Unsupported) UNSUPPORTED_MEDIA_TYPE else BAD_REQUEST },
    renderer = ProblemRenderer.Rfc9457(Body.auto<ProblemDetails>().toLens(), type = Uri.of("https://api.example.com/problems/validation-error"))
).then(handler)
```

`ProblemRenderer.Rfc9457` renders an RFC 9457 `application/problem+json` body. The `type` defaults to
`about:blank`; set it to a URI under your own domain to name the problem type without exposing your
stack:

```json
{
  "type": "https://api.example.com/problems/validation-error",
  "title": "Request validation failed",
  "status": 400,
  "instance": "/users",
  "invalidParams": [
    { "name": "Email", "reason": "must be a well-formed email address", "value": "not-an-email" }
  ]
}
```

### Example

{{< kotlin file="example.kt" >}}
