# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

<!--
How to use this file:
- Every user-facing change adds an entry under "Unreleased", in the same
  commit/PR as the change. Use the categories Added, Changed, Deprecated,
  Removed, Fixed, and Security. Write for users, not as a commit log.
- At release time, rename "Unreleased" to the version being released
  (e.g. "## [1.0.0] - 2026-12-11"), then start a fresh empty
  "Unreleased" section above it. The Release workflow copies that
  version's section into the GitHub Release notes.
- If you created your project from this template, delete the seeded
  Unreleased entries below first — they describe the template, not
  your project.
-->

## [Unreleased]

### Added

- Observability via spectro-kotlin 0.2.0: `Spectro.init` +
  `autoFlushOnBackground()` in the Application class and
  `SpectroOkHttpInterceptor` on the OkHttp client (client spans
  named by route pattern, `traceparent` propagation). Console-only
  by default — spans and logs go to Logcat and nothing leaves the
  device. A local collector endpoint can be set via
  `spectro.endpoint` in `local.properties` or `SPECTRO_ENDPOINT`;
  production export uses relay mode, never a credential baked
  into the APK. See README "Observability".

- This changelog, following Keep a Changelog; the Release workflow now
  uses the released version's section as the GitHub Release notes.
- Weekly Audit workflow: OSV-Scanner (pinned, checksum-verified) over
  in-job generated Gradle lockfiles, covering runtime, test, and
  build-tooling dependencies. A finding fails the job.
- Release signing: a gitignored `key.properties` at the repo root signs
  local release builds, and pushing a `v*` tag builds a signed APK + AAB
  in CI from repository secrets and publishes them on a GitHub Release.

### Changed

- Consolidated GitHub workflows into one cached CI workflow (Lint, Test,
  Build) plus Release, replacing the per-stage Check/Test/Build
  workflows. Only main writes the Gradle cache; configuration cache is
  on in CI.
- Dependency refresh: Kotlin 2.4.21 (2.5.0 still blocked by Hilt's
  Kotlin metadata cap), KSP 2.3.15, Hilt 2.61, hilt-navigation-compose
  1.4.0, OkHttp 5.5.1, navigation-compose 2.10.2, lifecycle 2.11.1,
  Coil 3.6.3 (3.7.0 needs Kotlin 2.5), MockK 1.14.13, core-ktx 1.19.1,
  activity-compose 1.13.0, ktlint Gradle plugin 15.0.1.
- Gradle wrapper 9.9.3 → 9.9.4 (Android lint errors on an outdated
  wrapper once a newer Gradle ships).

### Security

- Pinned patched build-tooling dependencies (guava, Bouncy Castle,
  jose4j, JDOM, Commons Lang, HttpClient) on the buildscript
  classpaths, forced the same patched versions in the tool
  configurations that resolve them separately (Android Lint tool,
  KSP/Hilt processor classpaths, precompiled script plugin
  accessors), and forced patched logback in the ktlint
  configuration, closing 16 Dependabot alerts. All were
  build-tooling only; none shipped in the APK, and runtime
  configurations are deliberately left unforced.
