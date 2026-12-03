## What changed

<!-- One paragraph. Link the issue with "Refs #12" if there is one. -->

## Why

<!-- The user-visible reason, not the implementation detail. -->

## How it was tested

- [ ] `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`
- [ ] Installed on a device (model / Android version):
- [ ] Checked light and dark theme
- [ ] Checked with Contacts + Phone permissions denied and granted
- [ ] Ran a call through both SIMs, if calling changed

## Screenshots

<!-- Required for UI changes: before/after, light and dark. -->

## Checklist

- [ ] No `INTERNET` permission, HTTP client, analytics or remote config added.
- [ ] No placeholder screens or controls that do nothing.
- [ ] Strings live in `strings.xml` where they are reused or user-facing copy.
- [ ] `CHANGELOG.md` updated under *Unreleased* for user-visible changes.
- [ ] New pure logic has a unit test.
