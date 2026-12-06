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

## CI

CI builds the release unsigned (no keystore is available there) to verify the
release configuration. To sign in CI, store the keystore and its passwords as
GitHub secrets in a protected environment and generate `key.properties` in the
workflow before building — not wired up yet.
