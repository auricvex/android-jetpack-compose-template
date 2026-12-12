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
    id("auricvex.android.library")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    id("auricvex.hilt")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}
android { namespace = "com.auricvex.template.core.data" }
dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.spectro.kotlin)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.ui)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    ksp(libs.androidx.room.compiler)
    ksp(libs.hilt.compiler)
}

detekt {
    config.setFrom(files("${rootProject.projectDir}/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    parallel = true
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
    android.set(true)
    filter {
        exclude("**/generated/**")
    }
}

// The buildscript pins above only raise the script classpath. Tool
// configurations (androidLintTool, the KSP/Hilt processor
// classpaths) resolve AGP/Hilt transitives separately, so force the
// same patched versions there too, referenced from the buildtool-*
// catalog pins so a catalog bump moves both. A force only applies
// where the dependency is already in the graph; none of these ships
// in the APK.
configurations.configureEach {
    // Tool configurations only, matched by name: the Android Lint
    // tool, detekt, ktlint, and the KSP/Hilt processor classpaths.
    // Never runtime/compile/test configurations, where a consumer's
    // own guava/Bouncy Castle/etc. must resolve exactly as declared
    // (e.g. guava-android must not be forced to the -jre variant).
    val toolConfiguration =
        name == "androidLintTool" ||
            name == "detekt" ||
            name == "ktlint" ||
            name == "ktlintRuleset" ||
            name.startsWith("ksp") ||
            name.startsWith("hiltAnnotationProcessor") ||
            (name.startsWith("_agp_internal_") && name.endsWith("kspClasspath"))
    if (toolConfiguration) {
        resolutionStrategy {
            force(
                "com.google.guava:guava:${libs.versions.buildtool.guava.get()}",
                "org.bouncycastle:bcprov-jdk18on:${libs.versions.buildtool.bouncycastle.get()}",
                "org.bouncycastle:bcpkix-jdk18on:${libs.versions.buildtool.bouncycastle.get()}",
                "org.bitbucket.b_c:jose4j:${libs.versions.buildtool.jose4j.get()}",
                "org.jdom:jdom2:${libs.versions.buildtool.jdom2.get()}",
                "org.apache.commons:commons-lang3:${libs.versions.buildtool.commons.lang3.get()}",
                "org.apache.httpcomponents:httpclient:${libs.versions.buildtool.httpclient.get()}",
            )
        }
    }
}
