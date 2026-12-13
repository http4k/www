---
title: About the docs
description: An explanation of how the http4k docs are organised
type: learn
---

We organise the http4k docs using the [Grand Unified Theory of Documentation](https://documentation.divio.com/). We believe an API should be easy to use without reading comments, so the http4k codebase has few of them. If you know your domain, your IDE is often all you need.

The theory describes four kinds of docs, depending on what you're here to do.

<img alt="grand unified theory of documentation" class="imageMid" src="/images/doc-system.png">

Most of the example code lives in the http4k repository, and our CI builds it with the rest of http4k. The examples include their imports, so they're a little longer, but they always compile and you can see where everything comes from.

### Concepts
http4k is built from a few function types. This section explains the thinking behind http4k, what each function type does and how they fit together.

If you're new to http4k, start with the [rationale](/overview/) and [HTTP](/ecosystem/http4k/concepts/http/) pages.

Read more about the theory behind Concepts [here](https://diataxis.fr/explanation/).

### Tutorials
Step-by-step guides through each of http4k's main areas. Start with the [first tutorial](/tutorial/your_first_http4k_app/) to get an app running.

Read more about the theory behind Tutorials [here](https://diataxis.fr/tutorials/).

### How-to guides
Most of the http4k docs are here: ready-made recipes for common problems. Whatever you're building, there's probably a recipe for it already. Each recipe has:

- The Gradle dependencies
- A short description of the problem
- A runnable code example

Solved something the recipes don't cover? Send us a new recipe, or improve an old one, using [this Markdown template](https://github.com/http4k/http4k/blob/master/.github/RECIPE_TEMPLATE.md).

Read more about the theory behind How-to guides [here](https://diataxis.fr/how-to-guides/).

### Ecosystem references
In order to "fly like a butterfly and sting like a bee", http4k is heavily modularised. This section has detailed technical notes on what each http4k module can do. It's more of a "what" than a "why".

Read more about the theory behind Reference guides [here](https://diataxis.fr/reference/).
