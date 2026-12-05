// Root build file: intentionally minimal.
// detekt and ktlint are applied and configured per-module. Declaring them
// here (apply false) or configuring them from a subprojects block breaks
// configuration: the plugins cannot see the Kotlin Gradle plugin classes
// from the root project classloader. See AGENTS.md.
