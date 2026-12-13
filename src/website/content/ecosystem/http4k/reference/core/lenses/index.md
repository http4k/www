---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: "Core: Lenses"
linkTitle: "Lenses"
description: "Get and set typesafe values on HTTP messages, and check that each one is present and valid."
weight: 4
---

To get values from an HTTP message, and to make sure that each value is present and valid, use a [Lens](https://www.schoolofhaskell.com/school/to-infinity-and-beyond/pick-of-the-week/basic-lensing).

A lens works in two directions: it can **get** a value from an HTTP message, or **set** a value on one. The http4k DSL points each lens at one part of the message, and says whether that part is required or optional.

Declare a lens in the form `<Location>.<configuration and mapping operations>.<terminator>`.

Each part of the message has its own location type, with configuration and mapping operations for that location:

| Location  | Starting type | Applicable to           | Multiplicity         | Requirement terminator | Examples                                                                                                                                                                                                                 |
-----------|---------------|-------------------------|----------------------|------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
| Query     | `String`      | `Request`               | Singular or multiple | Optional or Required   | `Query.optional("name")`<br/>`Query.required("name")`<br/>`Query.int().required("name")`<br/>`Query.localDate().multi.required("name")`<br/>`Query.map(::CustomType, { it.value }).required("name")`                     |
| Header    | `String`      | `Request` or `Response` | Singular or multiple | Optional or Required   | `Header.optional("name")`<br/>`Header.required("name")`<br/>`Header.int().required("name")`<br/>`Header.localDate().multi.required("name")`<br/>`Header.map(::CustomType, { it.value }).required("name")`                |
| Path      | `String`      | `Request`               | Singular             | Required               | `Path.of("name")`<br/>`Path.int().of("name")`<br/>`Path.map(::CustomType, { it.value }).of("name")`                                                                                                                      |
| FormField | `String`      | `WebForm`               | Singular or multiple | Optional or Required   | `FormField.optional("name")`<br/>`FormField.required("name")`<br/>`FormField.int().required("name")`<br/>`FormField.localDate().multi.required("name")`<br/>`FormField.map(::CustomType, { it.value }).required("name")` |
| Body      | `ByteBuffer`  | `Request` or `Response` | Singular             | Required               | `Body.string(ContentType.TEXT_PLAIN).toLens()`<br/>`Body.json().toLens()`<br/>`Body.webForm(Validator.Strict, FormField.required("name")).toLens()`                                                                      |

When you have declared a lens, use it on a target object to get or set the value:

- To get a value, use `<lens>.extract(<target>)`, or the shorter invoke form `<lens>(<target>)`.
- To set a value, use `<lens>.inject(<value>, <target>)`, or the shorter invoke form `<lens>(<value>, <target>)`.

## Example

{{< kotlin file="example.kt" >}}
