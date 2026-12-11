# android-jetpack-compose-template — per-project note

- Repo: auricvex/android-jetpack-compose-template (NOT yet created on GitHub).
  Local tree: /home/ubuntu/projects/android-jetpack-compose-template on dev VM.
- Stack: Kotlin 2.4.20, AGP 9.5.3, Gradle 9.9.4, JDK 17, Compose BOM 2026.12.00, compileSdk 37.2, targetSdk 37, minSdk 24. KSP 2.3.14, Hilt 2.60.1, Room 2.8.5, Retrofit 3.0.0.
- Modules: app, core:model (pure Kotlin), core:ui (Material 3 theme), core:data (Room/Retrofit/DataStore), feature:posts (deletable offline-first demo, JSONPlaceholder), build-logic (convention plugins).
- Commands: `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew lintDebug`. Emulator: ~/start-emulator.sh, ~/stop-emulator.sh when done.
- Conventions (repo AGENTS.md): MVVM + UDF, one StateFlow<UiState> per screen, state hoisting, Hilt/KSP only, type-safe Navigation Compose, no use case per repo method.
- Gotchas: AGP 9 built-in Kotlin — never apply org.jetbrains.kotlin.android. KSP is standalone 2.3.x since 2.3.0. Precompiled script plugins: no version in requests, plugin markers as implementation deps of build-logic/convention, libs accessor unavailable there (BOM/Hilt hardcoded in build-logic). core:data carries androidx.ui so the Compose plugin finds a runtime. Lint version-nag checks disabled in conventions. @Serializable routes need the serialization plugin in the module that defines them (:app, :feature:posts).
- Definition of done: assembleDebug + testDebugUnitTest + lintDebug pass, rename script tested on a copy, emulator install + launch with no FATAL, no secrets committed.
- Remaining: create GitHub repo, push, mark as template, enable security features; wire detekt/ktlint into CI.
