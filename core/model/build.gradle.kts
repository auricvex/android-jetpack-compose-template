// Same pins as the root build.gradle.kts buildscript block — a
// subproject's buildscript classpath does NOT inherit the root
// script's, so each script that applies plugins needs its own copy.
// AGP, Hilt, the Kotlin plugin and friends pull old versions of
// these libraries onto the script classpath, and Dependabot flags
// them. None of these ships in the APK. Keep in step with the root
// block.
buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath(libs.buildtool.guava)
        classpath(libs.buildtool.bcprov)
        classpath(libs.buildtool.bcpkix)
        classpath(libs.buildtool.jose4j)
        classpath(libs.buildtool.jdom2)
        classpath(libs.buildtool.commons.lang3)
        classpath(libs.buildtool.httpclient)
    }
}

plugins {
    id("auricvex.jvm.library")
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kotlin.serialization)
}
dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
}

// ktlint still bundles logback 1.3.14, which Dependabot flags
// (8 alerts). Force the patched line; ktlint runs on slf4j 2.x,
// which logback 1.5.x requires.
configurations.named("ktlint") {
    resolutionStrategy {
        force(
            "ch.qos.logback:logback-classic:${libs.versions.buildtool.logback.classic.get()}",
            "ch.qos.logback:logback-core:${libs.versions.buildtool.logback.core.get()}",
        )
    }
}

ktlint {
    filter {
        exclude("**/generated/**")
    }
}
