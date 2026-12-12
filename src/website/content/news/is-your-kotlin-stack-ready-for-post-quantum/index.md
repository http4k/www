---
title: "Is your Kotlin stack ready for post-quantum? Here's http4k's answer."
category: "Security"
description: "The NSA and eight of the biggest tech companies have said: move to post-quantum cryptography as soon as possible. Away from the hysteria, here's where http4k stands, and what Enterprise Edition users already have."
date: 2026-12-12
---

You'd have to be living under a rock to have missed that on 2 December, the NSA **[advised](https://www.nsa.gov/Press-Room/Press-Releases-Statements/Press-Release-View/Article/4662430/nsa-advises-immediate-transition-to-post-quantum-cryptography-to-protect-nation/)** owners, operators and vendors of US national security systems to **"immediately accelerate the transition to post-quantum cryptography"**. The same day, Amazon, Anthropic, Apple, Cloudflare, Google, Microsoft, OpenAI and Oracle put out a **[joint statement](https://openai.com/index/joint-statement-post-quantum-cryptography/)** backing it, and urging everyone "to accelerate the migration as soon as possible".

**TL;DR:** http4k runs no crypto of its own, ships FIPS-friendly defaults, and is ready for post-quantum keys and tokens today. http4k Enterprise Edition goes further: every module ships a signed cryptography bill of materials (CBOM), so the http4k part of your crypto inventory is already done.

<hr/>

#### Why does this matter now?

The NSA says frontier AI companies have disclosed recent discoveries to the US government that affect the security of some of the cryptography in use today. It also says:

> *"Adversaries are already collecting encrypted information to decrypt once the capabilities become available."*

That's harvest now, decrypt later. If your data security still matters in ten years, it's already exposed.

To be clear, we're definitely not in the market of running around shouting that there's an "immediate threat to your systems!", and nobody is saying that today's cryptography is broken. But a migration like this normally takes years, not weeks, so we want the http4k user-base to be ready well before it matters regardless of their own take, not scrambling later.

The first step on every list (the NSA's, the UK NCSC's and the EU's) is the same: get an inventory of where your systems use cryptography, and a check on your vendors' readiness. The NCSC wants that done by 2028. And if you are using http4k - that list includes us.

<hr/>

#### Where http4k stands as of v6.67.0.0-ee

With the above in mind, we did an audit of the http4k codebase, made a few tweaks and we're now in the following state as of the latest EE release (the next community http4k build will be in an identical position when it is released in the [new year](/distribution)):

- **No crypto of our own.** http4k names algorithms, and the JDK or a provider that you configure runs them. So your post-quantum TLS comes with your JDK: JDK 27 prefers the hybrid `X25519MLKEM768` key exchange by default, and http4k restricts nothing.
- **FIPS-friendly defaults.** We've checked every algorithm that http4k names by default against the FIPS-approved list, and changed the ones that weren't.
- **Ready for post-quantum keys and tokens.** JSON Web Key Sets read and publish ML-DSA keys, and http4k servers accept the bigger headers that post-quantum signatures will need (tl;dr: they're massive compared to today's JWTs!).

That's where we are, and we're going this now so that we're not the problem when you make the switch. Are the other core dependencies in your build in the same position?

<hr/>

#### For http4k Enterprise Edition: the bit we've already done for you

As an upgrade to our Supply Chain Security materials, every module in **[http4k Enterprise Edition](/enterprise/)** releases now ships a signed **cryptography bill of materials (CBOM)**, and **[http4k Verify](/news/introducing-http4k-verify/)** checks each one in your build, next to the JAR, SBOM, provenance and licence. That's the inventory for the http4k part of your stack, already done.

When someone does ask (your board, a customer, an auditor), you want the answer to be "we already did that", not "it was on offer and we didn't take it". If you're not on http4k Enterprise Edition yet, the CBOMs, Verify and LTS releases are all there today, helping you to look prepared.

<hr/>

#### Read more

Our full position is on one page, which we're keeping up to date: **[http4k.org/post-quantum](/post-quantum/)**.

If a supplier questionnaire has landed on your desk, or you want the CBOMs for your own inventory, email us at **[enterprise@http4k.org](mailto:enterprise@http4k.org)** and we can talk it through.

Stay quantum resistant!

#### // the http4k team
