# AGENTS.md — android-jetpack-compose-template

## Build & run
- `./gradlew assembleDebug` — debug APK
- `./gradlew testDebugUnitTest` — JVM unit tests
- `./gradlew lintDebug` — Android Lint (warningsAsErrors)
- Emulator on the dev VM: `~/start-emulator.sh`, then `~/stop-emulator.sh` when done. Never leave it running.
- `./gradlew :app:assembleRelease` — release APK. Signed only when `key.properties` exists at the repo root (see README "Release signing"); otherwise unsigned. Never commit a keystore or its passwords; `key.properties`, `*.jks`, `*.keystore` are gitignored.

## Stack
Kotlin 2.4.21, AGP 9.5.3, Gradle 9.9.4, JDK 17, Compose BOM 2026.12.00, compileSdk 37.2, targetSdk 37, minSdk 24, spectro-kotlin 0.2.0 (observability). Most versions in `gradle/libs.versions.toml`; AGP markers and the Compose BOM are pinned in `build-logic/convention`.

## Rules
- MVVM + UDF: one `StateFlow<UiState>` per screen, sealed UiState, never separate loading/error booleans.
- State hoisting: screen owns the ViewModel; leaf Composables get state + callbacks as parameters. Never read a ViewModel in a leaf Composable.
- Hilt only, KSP not KAPT. Type-safe Navigation Compose, `@Serializable` destinations.
- Domain/use-case layer only when orchestration is duplicated or combines repos. No use case per repository method.
- Repositories are the single source of truth; UI observes Room via Flow, `sync()` writes network to DB.
- No Firebase, KMP, Koin, Navigation 3, or strict MVI in v1.
- No secrets in code, no committed keystore / `local.properties`.
- Observability via spectro-kotlin only: `Spectro.init` in `TemplateApplication`, HTTP client spans + `traceparent` from `SpectroOkHttpInterceptor` in `core:data`. Console-only by default; the endpoint comes from `local.properties` / `SPECTRO_ENDPOINT` into `BuildConfig`, never a hardcoded endpoint or token — anything in the APK is public, so production export is relay mode (see README "Observability"). Span names are route patterns, never concrete URLs or IDs.

## Definition of done
`assembleDebug` + `testDebugUnitTest` + `lintDebug` + `detekt` + `ktlintCheck` pass, rename script tested on a copy, no secrets committed.

## Code quality
- `./gradlew detekt ktlintCheck` — detekt 1.23.8 + ktlint plugin 15.0.1, both applied
  and configured **per-module** in each module's `build.gradle.kts`. Do not move
  them into a convention plugin or configure them from the root `build.gradle.kts`
  or a `subprojects` block: either breaks configuration with `NoClassDefFoundError`
  for the Kotlin Gradle plugin classes.
- detekt is **not** applied to `core:model`: detekt 1.23.8 cannot run on a Kotlin
  JVM module with Kotlin 2.4.21 (`NoClassDefFoundError: KotlinJvmProjectExtension`).
  Re-enable it when a detekt release fixes that. ktlint still covers `core:model`.
- detekt config lives in `config/detekt/detekt.yml` (`maxIssues: 0`). `FunctionNaming`
  ignores `@Composable` functions (PascalCase is Compose convention). Fix findings
  by fixing code, never by disabling rules.
- `compileSdkMinor = 2` (compileSdk 37.2): Compose 1.13.1 requires 37.1+.
  `compileSdk` is an `Int` in AGP 9; the minor version is a separate property.
