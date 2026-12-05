# AGENTS.md — android-jetpack-compose-template

## Build & run
- `./gradlew assembleDebug` — debug APK
- `./gradlew testDebugUnitTest` — JVM unit tests
- `./gradlew lintDebug` — Android Lint (warningsAsErrors)
- Emulator on the dev VM: `~/start-emulator.sh`, then `~/stop-emulator.sh` when done. Never leave it running.

## Stack
Kotlin 2.4.20, AGP 9.1.1, Gradle 9.3.1, JDK 17, Compose BOM 2026.11.01, compileSdk/targetSdk 37, minSdk 24. Versions only in `gradle/libs.versions.toml`.

## Rules
- MVVM + UDF: one `StateFlow<UiState>` per screen, sealed UiState, never separate loading/error booleans.
- State hoisting: screen owns the ViewModel; leaf Composables get state + callbacks as parameters. Never read a ViewModel in a leaf Composable.
- Hilt only, KSP not KAPT. Type-safe Navigation Compose, `@Serializable` destinations.
- Domain/use-case layer only when orchestration is duplicated or combines repos. No use case per repository method.
- Repositories are the single source of truth; UI observes Room via Flow, `sync()` writes network to DB.
- No Firebase, KMP, Koin, Navigation 3, or strict MVI in v1.
- No secrets in code, no committed keystore / `local.properties`.

## Definition of done
`assembleDebug` + `testDebugUnitTest` + `lintDebug` pass, rename script tested on a copy, no secrets committed.
