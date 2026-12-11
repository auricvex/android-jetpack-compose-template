// Transitive build-tooling dependencies, pinned to patched versions.
// AGP, Hilt, the Kotlin plugin and friends pull old versions of these
// libraries onto the buildscript classpath, and Dependabot flags
// them (guava, Bouncy Castle, jose4j, JDOM, Commons Lang,
// HttpClient). Declaring the patched versions here as direct
// buildscript dependencies raises the resolved version by Gradle's
// highest-wins conflict resolution. None of these ships in the APK.
// Remove a line once the tool that pulls it in ships a fixed version.
//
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

// Root build file: intentionally minimal.
// detekt and ktlint are applied and configured per-module. Declaring them
// here (apply false) or configuring them from a subprojects block breaks
// configuration: the plugins cannot see the Kotlin Gradle plugin classes
// from the root project classloader. See AGENTS.md.
