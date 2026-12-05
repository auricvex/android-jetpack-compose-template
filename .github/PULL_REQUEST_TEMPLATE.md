## Summary

<!-- Brief description of what this PR does. -->

## Changes

<!-- List the key changes. -->

-

## Motivation

<!-- Why is this change needed? Link to related issues if applicable. -->

Closes #

## Checklist

- [ ] `./gradlew lintDebug detekt ktlintCheck` passes
- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew :app:assembleDebug` passes
- [ ] No Kotlin file exceeds 350 code lines
- [ ] Architecture holds (app wires only, `core` has no Android UI, features own their screens)
- [ ] Documentation updated (if applicable); README examples still work
- [ ] `scripts/rename.sh` still works after structural changes (if applicable)
