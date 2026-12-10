---
category: Reference
type: ecosystem
ecosystem: http4k Core
title: Format
description: Feature overview of the http4k-format modules
---

These modules read and write HTTP message bodies in different formats. Most of them auto-marshal bodies into data classes with **Lenses**.

- [DataFrame](dataframe/): extract Kotlin DataFrames from HTTP messages.
- [Fory](fory/): auto-marshal binary bodies with Apache Fory.
- [JSON](json/): auto-marshal JSON bodies with a choice of JSON libraries.
- [Toon](toon/): auto-marshal Toon bodies.
- [XML](xml/): read and write XML bodies, with auto-marshalling.
- [YAML](yaml/): auto-marshal YAML bodies with a choice of YAML libraries.
