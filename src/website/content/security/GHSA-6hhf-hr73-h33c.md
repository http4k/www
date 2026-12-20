---
draft: true
title: "GHSA-6hhf-hr73-h33c: DefaultCookieStorage accepted cookies scoped to multi-label public suffixes"
description: DefaultCookieStorage accepted a Set-Cookie Domain that was a multi-label public suffix such as co.uk, so one host could plant cookies on other hosts under the same suffix.
severity: MODERATE
GHSA: GHSA-6hhf-hr73-h33c
advisory: https://github.com/http4k/http4k/security/advisories/GHSA-6hhf-hr73-h33c
date: 2026-12-18
---

### Description

`DefaultCookieStorage` accepted a `Set-Cookie` `Domain` attribute that was a multi-label public suffix, such as `co.uk`, `github.io` or `herokuapp.com`. It
rejected only dotless suffixes such as `com`. A host under a shared suffix could set a cookie that the client then sent to every other host under that suffix.

A client is affected when it uses one cookie storage for more than one host under the same public suffix, and one of those hosts is controlled by an attacker.
The attacker can add cookies to requests for the other hosts, for example to fix a session, but cannot read their cookies.

The fix (`[Break]`) makes `DefaultCookieStorage` and `ClientFilters.Cookies` require a `CookieDomains` policy. `CookieDomains.HostOnly` sends every cookie back
only to the host that set it. `CookieDomains.PublicSuffixes` applies RFC 6265 §5.3 with a Public Suffix List lookup or file, such as `public_suffix_list.dat`
from [publicsuffix.org](https://publicsuffix.org/list/). `CookieDomains.Insecure` keeps the previous behaviour for callers with a deliberate need for it.

```kotlin
val client = ClientFilters.Cookies(CookieDomains.HostOnly).then(httpClient)
```

### Affected http4k modules & versions

- `http4k-core`
    - 6.48.0.0 to 6.68.0.0-ee

### Mitigation

Users of affected versions should upgrade to the corresponding fixed version as below. http4k EE subscribers can access the fixed LTS versions through the
dedicated http4k Maven instance. For more details about the http4k EE LTS versions, please contact [http4k enterprise support](mailto:enterprise@http4k.org).

| Version                    | Fixed Version | Availability                                  |
|----------------------------|---------------|-----------------------------------------------|
| >= 6.48.0.0, < 6.69.0.0-ee | 6.69.0.0-ee   | Community & [Enterprise Support](/enterprise) |

Older versions use `BasicCookieStorage`, which is covered by [GHSA-pr33-38xx-6r26](/security/ghsa-pr33-38xx-6r26).

For deployments that cannot upgrade immediately, wrap `DefaultCookieStorage` so that it removes the `Domain` attribute before it stores a cookie. Each cookie
then goes back only to the host that set it:

```kotlin
class HostOnlyCookieStorage(private val delegate: CookieStorage = DefaultCookieStorage()) : CookieStorage by delegate {
    override fun store(cookies: List<LocalCookie>) =
        delegate.store(cookies.map { it.copy(cookie = it.cookie.copy(domain = null)) })
}

val client = ClientFilters.Cookies(storage = HostOnlyCookieStorage()).then(httpClient)
```

Cookies that a host shares with its subdomains through `Domain` are then sent only to the host that set them.

### Resolution timeline

| Date/time (UTC)  | Notes                                                                                      |
|------------------|--------------------------------------------------------------------------------------------|
| 15/12/2026 13:53 | Reported privately via GitHub Security Advisories by [kta1kri](https://github.com/kta1kri) |
| 15/12/2026 17:40 | Fix committed (commit `5f195f7afd`)                                                        |
| 15/12/2026 18:57 | Fix released in http4k v6.69.0.0-ee                                                        |
| 21/12/2026 10:18 | Public disclosure                                                                          |
