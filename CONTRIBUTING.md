# Contributing

Thanks for wanting to help. This is a single-maintainer project with a strict
scope: a fast, private, offline dialer. Small focused patches are easier to
review than large ones.

## Ground rules

1. **No network.** Do not add the `INTERNET` permission, an HTTP client, an
   analytics SDK, crash reporting or remote config. `docs/PRIVACY.md` explains
   why, and CI enforces it.
2. **No fake UI.** Every visible control must do something real. Placeholder
   screens, dead buttons and lorem ipsum are rejected.
3. **No new dependencies** without a short note in the PR explaining size,
   licence and why the platform cannot do the job.
4. **No copied assets.** Icons come from `material-icons-extended`, fonts are
   OFL (licences already bundled). Do not paste Stitch or stock Phone raster
   assets into the repo.
5. **Keep it native.** Kotlin + Compose only. No WebView, no Flutter, no React
   Native.

## Development

```bash
git clone https://github.com/Monkey453qw/phone.git
cd phone
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

JDK 17 is required. The wrapper pins Gradle 9.4.1.

### Code style

- 4-space indent, trailing commas, 100-column soft limit.
- UI text goes through `strings.xml` once a string is used twice or is
  user-facing copy longer than a word.
- `core/` must stay free of Compose imports so it can be unit tested on the JVM.
- Prefer immutable state and `remember`ed helpers over singletons; the app is a
  single activity.
- Never block the main thread: contacts, call log and file exports run on
  `Dispatchers.IO`.

### Commits

Conventional Commits (`feat:`, `fix:`, `docs:`, `test:`, `chore:`). Keep the
subject under 72 characters. Reference issues with `Refs #12`.

### Tests

- Pure logic gets a JUnit test in `app/src/test/`.
- Anything touching permissions, Telecom or the call log needs a manual test
  note in the PR: device model, Android version, what you did, what happened.
- Screenshot changes should include a before/after image.

## Pull requests

1. Fork, branch from `main`, one topic per branch.
2. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`
   and make sure CI is green.
3. Fill in the PR template: what changed, why, how you tested, screenshots for
   UI changes.
4. Update `CHANGELOG.md` under *Unreleased* for user-visible changes.

## Reporting bugs

Open an issue with the bug template. Include the diagnostics file
(*Settings → Diagnostics → Export*) if the bug involves permissions, SIMs or
calling. It contains device and permission state only — no contacts, no numbers.
