# Releasing

No keystore is committed. The release build is signed when a `key.properties`
file exists at the repo root; without it the release builds unsigned.

## Local signing

Create the keystore once and back it up — losing it means you can never
publish an update to the same Play listing.

```sh
keytool -genkeypair -v -keystore release.keystore -alias release \
  -keyalg RSA -keysize 2048 -validity 10000
```

> PKCS12 keystores — what `keytool` creates by default — use the store
> password for the key as well and ignore a separate `-keypass` value. So
> use the same password for `storePassword` and `keyPassword` (when keytool
> asks for the key password, press Return to reuse the store password).
> A different key password fails the build with a cryptic
> "Given final block not properly padded" error. If you genuinely need
> separate passwords, create the keystore as JKS (`-storetype JKS`).

Create `key.properties` at the repo root (`storeFile` is relative to it):

```properties
storeFile=release.keystore
storePassword=<keystore password>
keyAlias=release
keyPassword=<key password>
```

Then build:

```sh
./gradlew :app:assembleRelease   # signed APK: app/build/outputs/apk/release/app-release.apk
./gradlew :app:bundleRelease     # signed AAB for Play: app/build/outputs/bundle/release/app-release.aab
```

`key.properties`, `*.jks` and `*.keystore` are gitignored.

## CI signing (GitHub Release)

Before tagging, rename the `CHANGELOG.md` "Unreleased" section to the
version being released (e.g. `## [1.0.0] - 2026-12-11`) and start a fresh
empty "Unreleased" above it — the workflow copies that version's section
into the GitHub Release notes.

Pushing a tag (`git tag v1.0 && git push origin v1.0`) runs
`.github/workflows/release.yml`: it runs the checks, builds a signed APK +
AAB, and publishes both on a GitHub Release. Signing reuses the same
`key.properties` mechanism as local builds — the workflow decodes the
keystore from secrets and writes `key.properties` before building, so there
is no separate signing logic in Gradle.

Add these four repository secrets (Settings -> Secrets and variables ->
Actions):

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | base64 of the release keystore file |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password |

```sh
base64 -w0 release.keystore   # Linux; on macOS: base64 release.keystore
```

If any secret is missing the run fails instead of publishing an unsigned
release. The keystore itself is never committed or uploaded as an artifact,
and GitHub masks the secret values in logs.

CI on other branches still builds the release unsigned (no keystore there),
which verifies the release configuration without any secrets.
