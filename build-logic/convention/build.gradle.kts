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

// The buildscript pins above only raise the script classpath. Tool
// configurations (androidLintTool, the KSP/Hilt processor classpaths,
// precompiled script plugin accessors) resolve AGP/Hilt transitives
// separately, so force the same patched versions there too. A force
// only applies where the dependency is already in the graph; none of
// these ships in the APK. Keep in step with the buildtool-* catalog
// pins.
configurations.configureEach {
    resolutionStrategy {
        force(
            "com.google.guava:guava:33.8.0-jre",
            "org.bouncycastle:bcprov-jdk18on:1.87",
            "org.bouncycastle:bcpkix-jdk18on:1.87",
            "org.bitbucket.b_c:jose4j:0.9.6",
            "org.jdom:jdom2:2.0.6.1",
            "org.apache.commons:commons-lang3:3.18.0",
            "org.apache.httpcomponents:httpclient:4.5.14",
        )
    }
}
