plugins {
    `kotlin-dsl`
}
dependencies {
    implementation("com.android.library:com.android.library.gradle.plugin:9.5.3")
    implementation("com.android.application:com.android.application.gradle.plugin:9.5.3")
    implementation("org.jetbrains.kotlin.android:org.jetbrains.kotlin.android.gradle.plugin:2.4.21")
    implementation("org.jetbrains.kotlin.plugin.compose:org.jetbrains.kotlin.plugin.compose.gradle.plugin:2.4.21")
    implementation("org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:2.4.21")
    implementation("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.15")
    implementation("com.google.dagger.hilt.android:com.google.dagger.hilt.android.gradle.plugin:2.61")
}

// The plugin dependencies above pull AGP/Hilt/Kotlin transitives
// onto this project's tool configurations (precompiled script
// plugin accessors), which resolve old, Dependabot-flagged versions
// separately from the modules' buildscript pins. This project is
// build tooling only — nothing here ships in the APK — so force the
// patched versions in every configuration, referenced from the
// buildtool-* catalog pins so a catalog bump moves both. A force
// only applies where the dependency is already in the graph.
configurations.configureEach {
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
