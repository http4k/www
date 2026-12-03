---
sitemap:
    disable: true
title: "http4k Verify"
tagline: "Trust every dependency. Verify every build."
layout: "product"
type: "product"
subdomain: verify
tier: pro
docs_link: https://http4k.org/ecosystem/enterprise/reference/verify/
launch_announcement: "https://www.http4k.org/news/introducing-http4k-verify/"
ee_included: "Get automated supply chain verification for every http4k dependency - giving your security team the assurance they need, with zero developer overhead."
description: "**http4k Verify** ensures the integrity of every http4k dependency in your build - automatically, before your code compiles."
pre_features_partial: shared/verify_why
navigation:
    -   name: docs
        title: Documentation
        url: https://http4k.org/ecosystem/enterprise/reference/verify/
    -   name: http4k Pro
        title: http4k Pro
        url: "https://http4k.org/pro"
    -   name: http4k Enterprise Edition
        title: http4k Enterprise Edition
        url: https://http4k.org/enterprise
features:
    -   title: "Zero<br/>Friction"
        icon: footprint
        colour: green
        description: "One Gradle plugin. **No CLI tools to install.** Every http4k dependency is verified automatically before compilation."
    -   title: Build-Time<br>Enforcement
        icon: testability
        colour: blue
        description: "If any artifact has been **tampered with**, the build fails. No silent failures, no runtime surprises. Supply chain integrity verified **before your code compiles**."
    -   title: Full<br/>Coverage
        icon: support
        colour: indigo
        description: "Covers all **200+ http4k modules** - verifies **JARs**, **CycloneDX SBOMs** and **CBOMs**, **SLSA provenance attestations**, and **license compliance reports** for every dependency."
    -   title: Enterprise<br>Ready
        icon: supportive
        colour: orange
        description: "Works seamlessly through **Artifactory**, **Nexus**, or any repository manager proxying **maven.http4k.org**. Fits into your existing infrastructure with no changes."
code_steps_title: "One line. That's it."
code_steps:
    -   title: "Apply the plugin"
        description: "Apply the Verify plugin to your build. Every http4k dependency is now verified before compilation."
        file: "build.gradle.kts"
        snippet: |
            plugins {
                id("org.http4k.verify") version "6.67.0.0-ee"
            }
    -   title: "Build"
        description: "On the first build, every artifact signature is verified and cached. Later builds have zero overhead."
        image: "verify-run.webp"
        frame: "none"
        alt: "Verification output"
---
