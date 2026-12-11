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

- This changelog, following Keep a Changelog; the Release workflow now
  uses the released version's section as the GitHub Release notes.
- Release signing: a gitignored `key.properties` at the repo root signs
  local release builds, and pushing a `v*` tag builds a signed APK + AAB
  in CI from repository secrets and publishes them on a GitHub Release.

### Changed

- Consolidated GitHub workflows into one cached CI workflow (Lint, Test,
  Build) plus Release, replacing the per-stage Check/Test/Build
  workflows. Only main writes the Gradle cache; configuration cache is
  on in CI.
- Gradle wrapper 9.9.3 → 9.9.4 (Android lint errors on an outdated
  wrapper once a newer Gradle ships).
