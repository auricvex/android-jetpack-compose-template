# android-jetpack-compose-template

A modern, production-ready starter template for Android apps built with Jetpack Compose.

Dual-licensed MIT OR Apache-2.0. See `LICENSE-MIT` and `LICENSE-APACHE`.

## Stack

- Kotlin 2.4.20, AGP 9.5.3, Gradle 9.9.4, JDK 17
- Compose BOM 2026.12.00 (Compose 1.13.1, Material 3 1.5.0), compileSdk 37.2, targetSdk 37, minSdk 24
- MVVM + unidirectional data flow, one `StateFlow<UiState>` per screen, state hoisting
- Hilt (KSP) for DI, type-safe Navigation Compose, Room, DataStore, Retrofit + kotlinx-serialization, Coil
- Dependency versions live in `gradle/libs.versions.toml`, except the AGP plugin markers and the Compose BOM, which are pinned in `build-logic/convention` (the catalog cannot be consumed there)

## Quick start

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

Open in Android Studio (recent stable, AGP 9.x / Kotlin 2.4.x) and run on an emulator or device.

## Release signing

Release builds are signed when a `key.properties` file exists at the repo
root; without it `./gradlew :app:assembleRelease` builds an unsigned APK.
`key.properties`, `*.jks` and `*.keystore` are gitignored — never commit a
keystore or its passwords.

```sh
# 1. Create a keystore (once per app, keep it backed up — losing it means
#    you can never publish an update to the same Play listing).
keytool -genkeypair -v -keystore release.keystore -alias release \
  -keyalg RSA -keysize 2048 -validity 10000

# 2. Create key.properties at the repo root (storeFile is relative to it).
cat > key.properties <<EOF
storeFile=release.keystore
storePassword=<keystore password>
keyAlias=release
keyPassword=<key password>
EOF

# 3. Build the signed release APK.
./gradlew :app:assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

To sign with a different keystore per flavour or environment, point
`storeFile` at it; the build reads whatever `key.properties` says.

For CI, push a tag (`git tag v1.0 && git push origin v1.0`) — the release
workflow signs with the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`
and `KEY_PASSWORD` secrets and publishes the signed APK + AAB on a GitHub
Release. See `RELEASING.md`.

## Layout

```
app/            # wiring only: Application, NavHost, MainActivity
core/model/     # pure Kotlin models, no Android deps
core/ui/        # Material 3 theme / design system
core/data/      # Room, Retrofit, DataStore, repositories
feature/posts/  # ONE deletable demo: posts list + detail, offline-first (Room as source of truth, sync() from network)
build-logic/    # Gradle convention plugins
```

Delete `feature/posts/` and its references in `app/` to start from an empty app. The demo uses JSONPlaceholder posts, no API key needed.

## Rename

```sh
./scripts/rename.sh my-app com.example.myapp
```

Renames the package, applicationId, namespace, and docs. Tested on a copy: `./gradlew assembleDebug` passes after rename.

## Notes

- AGP 9 has built-in Kotlin: do not re-add `org.jetbrains.kotlin.android`. Compose uses `org.jetbrains.kotlin.plugin.compose`.
- KSP is decoupled from Kotlin since 2.3.0: KSP 2.3.14 is used with Kotlin 2.4.20.
- `core/data` carries the Compose runtime dep because the library convention applies the Compose plugin; it does not use Compose UI itself. See `AGENTS.md`.
- Release signing: no keystore is committed. Use `key.properties` locally (gitignored) and GitHub secrets in CI. See `RELEASING.md`.
