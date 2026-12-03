# Changelog

All notable changes to `phone` are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Planned
- Recents backed by `CallLog` with per-contact grouping and callback.
- Contacts tab with favourites and per-contact call history.
- Default-dialer role, `InCallService` and a full in-call screen (answer,
  decline, hold, mute, speaker, DTMF during call, dual-SIM selection).
- Incoming-call notification with full-screen intent and lock-screen behaviour.
- Voicemail tab (carrier voicemail only, no transcription).
- Roborazzi screenshot tests published to `docs/screenshots/`.

## [0.1.1] - 2026-12-03

Dark-mode legibility and a real dock.

### Fixed
- Keys, cards, pills and the delete button were near-invisible in dark mode
  because the raised surface sat on `surface` and a black shadow cannot show on
  near-black. Tactile surfaces now use `surfaceContainerHigh` with a stronger
  highlight border.
- The dock's two items looked identical in dark mode; the current screen is now
  the only raised, tinted chip.

### Added
- `ui/PhoneShell` owns the destination switch and dock, so the app and the
  screenshot tests render the same tree.
- Roborazzi screenshot tests (keypad and settings, light and dark), rendered on
  CI and published in `docs/screenshots/`.

## [0.1.0] - 2026-12-03

First public preview. Keypad-first, fully offline, calls hand off to the system
dialer.

### Added
- Native Compose app `com.monkey453qw.phone`, minSdk 33, targetSdk 36,
  compileSdk 37.1, packaged as `phone`.
- *Tactile Dial* design system: light/dark colour schemes, Alata / Instrument
  Sans / Red Hat Mono type scale, tactile raised/pressed surfaces, switches,
  segmented control, status pills.
- Keypad with T9 search across the device address book, exact-match contact
  resolution, DTMF tone playback, haptic feedback, `+` and voicemail long-press
  shortcuts, delete/clear.
- Call handoff: `ACTION_CALL` when `CALL_PHONE` is granted, otherwise
  `ACTION_DIAL`; emergency numbers always go to the platform dialer.
- Settings: theme mode, dialpad tones, haptics, permission rows with inline
  grant, SIM account list, default-dialer status, offline status.
- Readiness checks for battery optimisation, notifications and full-screen
  intent permission.
- Diagnostics report (device, permissions, telecom state, in-app log) exported
  to `Downloads/` or copied to the clipboard.
- In-app licence viewer for Apache-2.0 and the three OFL fonts.
- Unit tests for number normalisation, T9 mapping, formatting and duration.
- CI (build, unit tests, lint) and tag-driven release workflow.

### Known limitations
- Does not hold the default-dialer role; incoming calls stay with the stock
  Phone app.
- No in-call UI yet.
- No recents or contacts tab yet.
- Debug APK is large because tooling and the extended icon set are bundled;
  release builds are minified.
