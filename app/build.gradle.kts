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
    id("auricvex.android.application")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    id("auricvex.hilt")
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}
// Observability endpoint (spectro): empty means console-only — spans
// and logs go to Logcat and nothing leaves the device. Point it at a
// local collector via `spectro.endpoint` in the gitignored
// local.properties, or the SPECTRO_ENDPOINT environment variable in
// CI. Never bake a credential into the APK; production export uses
// spectro relay mode instead (see README "Observability").
val spectroEndpoint =
    providers
        .environmentVariable("SPECTRO_ENDPOINT")
        .orElse(
            providers
                .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
                .asText
                .map { text ->
                    text
                        .lineSequence()
                        .map { it.trim() }
                        .firstOrNull { it.startsWith("spectro.endpoint=") }
                        ?.substringAfter('=')
                        ?.trim()
                        .orEmpty()
                },
        ).getOrElse("")
require(spectroEndpoint.none { it == '"' || it == '\\' }) {
    "spectro endpoint must not contain quotes or backslashes"
}

android {
    namespace = "com.auricvex.template"
    buildFeatures { buildConfig = true }
    defaultConfig {
        buildConfigField("String", "SPECTRO_ENDPOINT", "\"$spectroEndpoint\"")
    }
}
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":core:data"))
    implementation(project(":feature:posts"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.spectro.kotlin)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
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
