# Releasing

No keystore is committed. Locally, create a gitignored `key.properties` with storeFile/storePassword/keyAlias/keyPassword and sign with `./gradlew bundleRelease`. In CI, use GitHub secrets for the same values in a protected environment.
