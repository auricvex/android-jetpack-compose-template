# BUILD_REPORT — android-jetpack-compose-template

Built on dev VM, 2026-12-06. Local only, no GitHub repo yet.

## Pinned stack (verified by building)
- Kotlin 2.4.20, AGP 9.1.1, Gradle 9.3.1, JDK 17.0.21.1
- Compose BOM 2026.11.01 (Compose 1.13, Material 3 1.5.0), compileSdk 37, targetSdk 37, minSdk 24
- KSP 2.3.14 (decoupled from Kotlin since 2.3.0; the old `2.4.20-1.0.28` form does not resolve)
- Hilt 2.60.1, Room 2.8.5, Retrofit 3.0.0, OkHttp 5.0.0, kotlinx-serialization 1.11.0, Coroutines 1.11.0, Navigation Compose 2.9.8, Lifecycle 2.9.4, Coil 3.3.0, DataStore 1.2.0, MockK 1.14.0
- All versions in `gradle/libs.versions.toml`, except two deliberate hardcodes in `build-logic/` (BOM 2026.11.01 and Hilt 2.60.1, because the `libs` accessor is not available in precompiled script plugins)

## Module tree
app/ (Application, NavHost, MainActivity), core/model/ (pure Kotlin Post), core/ui/ (Material 3 TemplateTheme), core/data/ (PostApi, Room AppDatabase/PostDao/PostEntity, PostRepository, DataModule), feature/posts/ (PostsViewModel + PostsScreen, PostDetailViewModel + PostDetailScreen, offline-first), build-logic/ (convention plugins), gradle/libs.versions.toml

## Verification (all on dev VM, exit 0)
- `./gradlew :app:assembleDebug` — BUILD SUCCESSFUL
- `./gradlew testDebugUnitTest` — BUILD SUCCESSFUL (PostTest, PostRepositoryTest, PostsViewModelTest)
- `./gradlew lintDebug` — BUILD SUCCESSFUL (after disabling version-nag checks NewerVersionAvailable / GradleDependency / AndroidGradlePluginVersion, which otherwise fail on any pinned version)
- Rename test: `cp -r` to /tmp/rename-test, `./scripts/rename.sh my-app com.example.myapp`, zero `auricvex.template` left, `./gradlew :app:assembleDebug` — BUILD SUCCESSFUL
- Emulator: headless-36, `adb install -r app-debug.apk` Success, `am start -W` Complete, process stayed alive (PID 3856), no FATAL. Emulator stopped afterwards with ~/stop-emulator.sh.

## Bugs found by verification (all fixed)
1. KSP `2.4.20-1.0.28` does not resolve — KSP is standalone 2.3.x since 2.3.0, use 2.3.14.
2. AGP 9 built-in Kotlin: `org.jetbrains.kotlin.android` must NOT be applied (AGP 9 fails the build if it is). Only `org.jetbrains.kotlin.plugin.compose`.
3. Precompiled script plugins: no version in plugin requests; plugin markers must be `implementation` deps of build-logic/convention; `libs` accessor is not available there — hardcode BOM/Hilt coordinates in build-logic.
4. Compose plugin on a non-UI module (`core:data`) fails without a Compose runtime on the classpath — `core:data` carries `androidx.ui` for that reason; it does not use Compose UI.
5. Lint `warningsAsErrors` + version-nag checks = 25 errors on any pinned version — disabled those three checks in the conventions.
6. `hiltViewModel` moved to `androidx.hilt.lifecycle.viewmodel.compose` — updated import.
7. App crashed on launch: `Serializer for class 'PostsList' is not found` — the `@Serializable` route classes live in `:app` and `:feature:posts`, so those modules must also apply the kotlin-serialization plugin. Fixed, rebuilt, emulator run passes.

## Remaining (needs Ade approval)
- Create GitHub repo auricvex/android-jetpack-compose-template, push, mark as template, enable security features (same set as rust-library-template), verify community health 100%.
- detekt / ktlint: config files are present (`config/detekt/detekt.yml`, `.editorconfig`) but the Gradle plugins are not yet wired into CI — add a `quality` workflow step once detekt/ktlint versions are verified against this toolchain.
- Consider bumping to the versions lint reports as newer (Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, BOM 2026.12.00) in a follow-up, deliberately — not silently.
