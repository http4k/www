---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Testing: WebDriver (Datastar)"
linkTitle: "WebDriver (Datastar)"
aliases:
  - /ecosystem/http4k/reference/webdriver-datastar/
description: Feature overview of the http4k-testing-webdriver-datastar module
---


### Installation (Gradle)

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-testing-webdriver-datastar")
}
```

### About

A [Datastar](/ecosystem/http4k/reference/web/datastar/)-aware extension of the
[http4k-testing-webdriver](/ecosystem/http4k/reference/testing/webdriver/) module. It runs completely out of container (no
network, no browser) for ultra fast tests, while simulating just enough of a Datastar v1 browser to drive a reactive
app end-to-end with the standard Selenium WebDriver API.

When an event fires, the driver sends the action to your app with the page's signals, reads the returned Server-Sent
Events, and applies them to its in-memory DOM, as Datastar does in a browser.

| Feature | Supported |
|---------|-----------|
| Attributes | `data-signals`, `data-computed`, `data-indicator`, `data-text`, `data-show`, `data-class`, `data-attr`, `data-bind`, `data-on`, `data-init`, `data-ignore-morph` |
| Events | `click`, `submit`, `input`, `change` and `load`. `sendKeys()` fires `keydown`, and `drag()` fires the drag and drop events |
| Modifiers | `__once` and `__window`. Timing modifiers such as `__debounce` fire straight away |
| Actions | `@get`, `@post`, `@put`, `@patch` and `@delete`, with the page's cookies. Relative URLs resolve against the page |
| Patches | `datastar-patch-elements` with every `MorphMode`, and `datastar-patch-signals` |
| Live streams | Events from an open SSE stream are applied before each element lookup. Streams close on navigation and `quit()` |

Any other Datastar attribute, event or modifier throws `UnsupportedDatastarExpression`, so a test can't pass on
behaviour the driver doesn't model.

#### Code

{{< kotlin file="example.kt" >}}

### Live streams

By default the driver applies the events that have arrived on open streams before each element lookup. To control
this yourself, construct it with `autoSettle = false` and call `settle()`.

`actions()` lists the actions the page fired since it loaded, with each method, URI and status.

### Plugins

Pass `plugins` to model what the driver doesn't:

- An `AttributePlugin` models a `data-*` attribute. A plugin with the name of a built-in attribute replaces it.
- A `WatcherPlugin` sees every element that a patch carries.

#### Code

{{< kotlin file="plugins.kt" >}}

[http4k]: https://http4k.org
[Datastar]: https://data-star.dev
