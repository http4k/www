import org.gradle.api.JavaVersion.VERSION_21
import java.net.URI
import nl.littlerobots.vcu.plugin.resolver.VersionSelectors
import nl.littlerobots.vcu.plugin.versionSelector

plugins {
    alias(libs.plugins.typeflows)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    alias(libs.plugins.version.catalog.update)
    alias(libs.plugins.powerAssert)
}

kotlin {
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    compilerOptions {
        freeCompilerArgs.add("-Xreturn-value-checker=disable")
    }
}

buildscript {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

apply(plugin = "java")
apply(plugin = "kotlin")

val http4kMavenUser: String = project.findProperty("http4kMavenUser") as? String ?: System.getenv("HTTP4K_MAVEN_USER")
val http4kMavenPassword: String = project.findProperty("http4kMavenPassword") as? String ?: System.getenv("HTTP4K_MAVEN_PASSWORD")

repositories {
    mavenLocal()
    maven {
        credentials {
            username = http4kMavenUser
            password = http4kMavenPassword
        }
        url = URI("https://maven.http4k.org")
    }
    mavenCentral()
}

versionCatalogUpdate {
    versionSelector { it.candidate.version.endsWith("-ee") || VersionSelectors.PREFER_STABLE.select(it) }
}

tasks {
    java {
        sourceCompatibility = VERSION_21
        targetCompatibility = VERSION_21
    }
    withType<Test> {
        useJUnitPlatform()
        jvmArgs = listOf("--enable-preview")
    }
}

dependencies {

    typeflowsApi(libs.typeflows.github)
    typeflowsApi(libs.typeflows.github.marketplace)
    typeflowsApi(libs.http4k.standards)

    testImplementation(platform("org.http4k:http4k-bom:${providers.gradleProperty("http4k_version").get()}"))
    testImplementation(platform(libs.forkhandles.bom))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.http4k.core)
    testImplementation(libs.http4k.validation)
    testImplementation(libs.http4k.incubator)
    testImplementation(libs.http4k.postbox)
    testImplementation(libs.bundles.http4k.ai)
    testImplementation(libs.bundles.http4k.api)
    testImplementation(libs.bundles.http4k.clients)
    testImplementation(libs.bundles.http4k.fanbelt)
    testImplementation(libs.bundles.http4k.formats)
    testImplementation(libs.bundles.http4k.ops)
    testImplementation(libs.bundles.http4k.misc)
    testImplementation(libs.bundles.http4k.platform)
    testImplementation(libs.bundles.http4k.security)
    testImplementation(libs.bundles.http4k.servers)
    testImplementation(libs.bundles.http4k.serverless)
    testImplementation(libs.bundles.http4k.template)
    testImplementation(libs.bundles.http4k.testing)
    testImplementation(libs.bundles.http4k.tools)
    testImplementation(libs.bundles.http4k.web)
    testImplementation(libs.bundles.http4k.connect.ai)
    testImplementation(libs.bundles.http4k.connect.amazon)
    testImplementation(libs.bundles.http4k.connect.other)
    testImplementation(libs.bundles.http4k.connect.storage)

    testImplementation(libs.bundles.junit)
    testImplementation(libs.javax.servlet.api)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(libs.moshi.metadata.reflect)
    testImplementation(libs.kotshi.api)
    kspTest(libs.kotshi.compiler)
    testImplementation(libs.opentelemetry.sdk.testing)
    testImplementation(libs.mock4k)
    testImplementation(libs.amazon.s3)
    testImplementation(libs.azure.search.documents) {
        exclude(group = "io.netty", module = "netty-transport-native-kqueue")
    }
    testImplementation(libs.google.http.client)
    testImplementation(libs.opentelemetry.aws.xray.propagator)
    testImplementation(libs.graphql.kotlin.schema.generator)
    testImplementation(libs.aws.lambda.java.events)
    testImplementation(libs.redis.jedis)
    testImplementation(libs.hikaricp)
}

sourceSets {
    test {
        kotlin {
            srcDir("$projectDir/src/website")
            exclude("**/*.kts")
        }
        resources.srcDir("$projectDir/src/website")
    }
}
