---
title: Supply Chain Security
description: Cryptographically signed provenance, SBOMs and CBOMs for every http4k artifact, exclusively for http4k Enterprise Edition subscribers.
type: solutions
email: enterprise@http4k.org
highlights:
    -   title: SLSA Level 2 Provenance
        description: Know exactly where every artifact came from. Each build is cryptographically linked to the source commit and CI pipeline that produced it, giving your security team complete traceability.
        icon: "/images/footprint.svg"
    -   title: CycloneDX SBOMs and CBOMs
        description: Stay ahead of compliance requirements with machine-readable Software Bills of Materials for every module, ready for audit and vulnerability scanning out of the box, and a Cryptography Bill of Materials for each.
        icon: "/images/connections.svg"
    -   title: License Compliance
        description: Signed, per-module license reports delivered with every artifact - ready for audit and regulatory review.
        icon: "/images/supportive.svg"
faq:
    -   question: "How do I get access to the http4k Enterprise Repository?"
        answer: Repository credentials are included with your http4k Enterprise Edition subscription. Contact enterprise@http4k.org to get started.
    -   question: "What SLSA level do http4k artifacts achieve?"
        answer: All artifacts achieve SLSA Build Level 2 as standard, with the signing step isolated from the build. Full SLSA Level 3 - non-falsifiable provenance on dedicated, hardened build infrastructure - is available as a bespoke engagement for customers with enhanced compliance requirements.
    -   question: "Where do I get the public key for verification?"
        answer: The http4k signing keys are published at https://http4k.org/.well-known/cosign-keys.json. The http4k Verify plugin downloads this automatically. For manual verification, extract the public key from the key list document.
    -   question: "Are community (org.http4k) artifacts also covered?"
        answer: Yes. Both community (org.http4k) and pro (org.http4k.pro) artifacts published to the http4k Enterprise Repository include full provenance, SBOMs, CBOMs, and cosign signatures.
    -   question: "Where are provenance artifacts published?"
        answer: All provenance artifacts - SBOMs, CBOMs, signed JARs, license reports, and SLSA attestations - are delivered through the http4k Enterprise Repository at **[maven.http4k.org](https://maven.http4k.org)** as part of your Enterprise Edition subscription.
---

As part of the **http4k Enterprise Edition**, every http4k artifact is published with cryptographically signed provenance, complete dependency transparency, and verified build attestations - giving your organisation the supply chain assurance it needs to ship with confidence.

Security teams, customers and auditors increasingly ask for evidence that the third-party components in a build are the ones their authors published. The **EU Cyber Resilience Act** brings vulnerability reporting obligations from **11 September 2026**, and its full requirements - machine-readable SBOMs and due diligence over integrated components - from December 2027. **PCI DSS 4.0.1** and **NIST SSDF** (SP 800-218) push the same way. http4k delivers this out of the box - every build produces **SLSA Level 2 provenance** linking artifacts to the exact source commit and CI pipeline, **CycloneDX SBOMs** detailing all transitive dependencies, and **cosign signatures** with trusted timestamps from the Sigstore Timestamp Authority. Enterprise customers also receive **advance notice of vulnerabilities** in http4k, under embargo and before public disclosure - see the [CVD policy](/cvd-policy/#advance-notice-to-enterprise-customers).

## What Gets Published, When, and Where

For every http4k module, the following provenance artifacts are published to **[maven.http4k.org](https://maven.http4k.org)** as classified Maven artifacts alongside the standard JARs and POMs:

<table class="table" style="max-width: 90%">
<thead><tr><th>Artifact</th><th>Description</th></tr></thead>
<tbody>
<tr><td><strong>CycloneDX SBOM</strong></td><td>Machine-readable bill of materials listing all transitive dependencies</td></tr>
<tr><td><strong>CycloneDX CBOM</strong></td><td>Cryptography bill of materials listing the algorithms and protocols the module uses</td></tr>
<tr><td><strong>JAR signature</strong></td><td>Cosign signature bundle for the compiled JAR</td></tr>
<tr><td><strong>License report</strong></td><td>Curated license compliance report for all dependencies</td></tr>
<tr><td><strong>SLSA provenance</strong></td><td>Build L2 provenance attestation linking artifact to source commit and CI pipeline</td></tr>
<tr><td><strong>Cosign bundles</strong></td><td>Sigstore signature bundle for each of the above, with trusted timestamps</td></tr>
</tbody>
</table>

Artifacts published to Maven Central carry PGP signatures. See [Distribution & release channels](/distribution/) for how the two channels differ.

See the [Enterprise Repository reference](/ecosystem/enterprise/reference/repository/) for Maven coordinates, repository layout, and setup guides.

## License Compliance

Every http4k module includes a **signed license compliance report** listing the licenses of all transitive dependencies, checked against http4k's curated approved license list. This gives your legal and compliance teams immediate visibility into the licensing of every component in your dependency tree.

Each report is signed with the same cosign key as all other provenance artifacts, and covers the specific module's transitive dependencies - so you get exactly the license information relevant to the http4k modules you actually use.

## SLSA Provenance Format

Each provenance attestation follows the [in-toto Statement v1](https://in-toto.io/Statement/v1) specification with a [SLSA Provenance v1](https://slsa.dev/provenance/v1) predicate. The attestation links each artifact to:

- The **exact git commit** that produced it
- The **GitHub Actions workflow** that built it
- The **build invocation ID** for full traceability
- **SHA-256 digests** of all subject artifacts

## Build Isolation

Provenance signing runs in a dedicated CI job, separate from the job that compiles the code. The build job holds no signing keys; a separate signing job - running no build logic - signs the artifacts and publishes them. This defence-in-depth reduces the risk of a compromised build tampering with signatures or exfiltrating signing material.

## SLSA Level 3 Provenance

All http4k Enterprise Edition artifacts are published with **SLSA Build Level 2** provenance as standard, generated on hosted GitHub Actions infrastructure with signing isolated from the build (see Build Isolation, above).

**SLSA Level 3** raises the bar further, requiring *non-falsifiable* provenance produced by a build platform whose signing identity is unreachable by the build itself. For organisations with enhanced compliance requirements, we offer L3 provenance as a **bespoke engagement** on dedicated, hardened build infrastructure.

To discuss SLSA Level 3 provenance for your organisation, [contact us](mailto:enterprise@http4k.org).

## Verifying Artifacts

The **[http4k Verify](/ecosystem/enterprise/reference/verify/)** plugin provides automatic build-time verification of all http4k artifact signatures. It exports all verification artifacts (SBOMs, CBOMs, provenance, license reports, sigstore bundles) to your project directory for independent inspection, and generates a JSON attestation report as proof that your http4k dependencies were validated.

See the [http4k Verify reference documentation](/ecosystem/enterprise/reference/verify/) for full setup, configuration, and usage details - including manual verification with cosign and Gradle's built-in dependency verification.


