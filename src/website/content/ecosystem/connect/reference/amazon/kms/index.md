---
category: Reference
type: ecosystem
ecosystem: http4k Connect
title: "AWS: KMS"
linkTitle: "KMS"
description: Feature overview of the http4k Connect AWS KMS modules
---

```kotlin
dependencies {
    {{< http4k_bom >}}
    implementation("org.http4k:http4k-connect-amazon-kms")
    implementation("org.http4k:http4k-connect-amazon-kms-fake")
}
```


The KMS connector provides the following Actions:

     *  CreateKey
     *  Decapsulate
     *  DescribeKey
     *  Decrypt
     *  Encapsulate
     *  Encrypt
     *  GetPublicKey
     *  ListKeys
     *  ScheduleKeyDeletion
     *  Sign
     *  Verify

### Example usage

{{< kotlin file="example.kt" >}}

### Post-quantum signing with ML-DSA

KMS signs up to 4096 bytes. For a larger message, compute its mu locally and sign that with `MessageType.EXTERNAL_MU`.

{{< kotlin file="ml_dsa.kt" >}}

### Post-quantum key encapsulation with ML-KEM

{{< kotlin file="ml_kem.kt" >}}

The client APIs utilise the `http4k-platform-aws` module for request signing, which means no dependencies on the incredibly fat
Amazon-SDK JARs. This means this integration is perfect for running Serverless Lambdas where binary size is a
performance factor.

The FakeKMS signs, verifies and encapsulates with real keys. `Encrypt` and `Decrypt` only reverse the bytes.

### Default Fake port: 45302

To start:

{{< kotlin file="fake.kt" >}}
