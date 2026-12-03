# phone

An offline, native Android dialer. Kotlin, Jetpack Compose, Material 3, no network
permission of any kind.

`phone` replaces the stock Google Phone dialer on Android 13 and newer with a
tactile, high-contrast keypad built around one rule: **your calls, contacts and
call log never leave the device.**

> **Status: 0.1.0 preview.** The keypad, contact search, SIM overview and the
> diagnostics/settings screens work end to end. Calls are handed to the system
> Phone app for now; the default-dialer role, Recents and the in-call screen land
> in 0.2.0. See [docs/ROADMAP.md](docs/ROADMAP.md) for the exact split.

<p align="center">
  <img src="docs/screenshots/keypad-light.png" width="250" alt="Keypad in light theme, showing the number 98765 43210" />
  <img src="docs/screenshots/keypad-dark.png" width="250" alt="Keypad in dark theme" />
  <img src="docs/screenshots/settings-light.png" width="250" alt="Settings screen in light theme" />
</p>

<p align="center"><em>Rendered from the real Compose tree by Roborazzi on CI.
Device rows show Robolectric's test labels; everything else is production UI.</em></p>

## What works today

- **Keypad** — T9 name search over your local address book, DTMF tones, haptic
  ticks, long-press `0` for `+`, long-press `1` for the carrier voicemail number,
  long-press backspace to clear.
- **Calling** — `CALL_PHONE` dials directly; without it the system dialer opens
  prefilled. Emergency numbers are always handed to the platform dialer.
- **Settings** — theme (system/light/dark), dialpad tones, haptics, permission
  state, SIM accounts, battery/notification/full-screen readiness checks.
- **Diagnostics** — one tap writes a plain-text report to `Downloads/`; nothing
  is uploaded. Useful when a vendor skin (Funtouch, MIUI, One UI) blocks a call
  flow.
- **Offline** — the manifest declares no `INTERNET` permission, and the build
  fails if one is added (see [docs/PRIVACY.md](docs/PRIVACY.md)).

## Requirements

- Android 13 (API 33) or newer, ARM64.
- ~10 MB installed.

## Install

1. Download `phone-<version>.apk` from [Releases](../../releases).
2. Open it on the phone and allow install from that app when prompted
   (Funtouch: *Settings → Apps → Special app access → Install unknown apps*).
3. Open `phone`, grant **Contacts** for T9 search, and **Phone** to dial
   directly.
4. Keep the stock Phone app installed until 0.2.0 ships the in-call screen; it
   remains the fallback dialer.

Do **not** set `phone` as the default dialer yet — 0.1.0 does not implement
`InCallService`, so incoming calls must stay with the stock app.

## Build from source

```bash
git clone https://github.com/Monkey453qw/phone.git
cd phone
# local.properties with sdk.dir=/path/to/android-sdk
./gradlew :app:assembleDebug
```

Toolchain: JDK 17, Gradle 9.4.1 (wrapper), AGP 9.2.0 with built-in Kotlin
2.4.10, `compileSdk 37.1`, `minSdk 33`, `targetSdk 36`. Dependencies are pinned
in [gradle/libs.versions.toml](gradle/libs.versions.toml).

```bash
./gradlew :app:testDebugUnitTest   # pure-Kotlin unit tests
./gradlew :app:lintDebug           # Android lint, warnings are errors
```

## Design

The UI follows the *Tactile Dial* design language: a `#E7E7F3` porcelain
surface, `#11131B` ink, layered light/shadow borders that imitate soft
neumorphic depth, Alata for display text, Instrument Sans for UI text and Red
Hat Mono for digits. See [docs/DESIGN.md](docs/DESIGN.md) for tokens, spacing
and the reasoning behind the "approximate neumorphism" approach.

## Project layout

```
app/src/main/kotlin/com/monkey453qw/phone/
  core/        contacts, calling, SIM, settings, diagnostics (no UI)
  ui/theme/    colour, type, shape, Material 3 scheme
  ui/components/  tactile surfaces, switches, pills
  ui/screens/  keypad, settings
docs/          design, architecture, privacy, device setup, roadmap
```

## Contributing

Bug reports and pull requests are welcome — read
[CONTRIBUTING.md](CONTRIBUTING.md) first. Security issues go through
[SECURITY.md](SECURITY.md), not the public tracker.

## Licence

Apache-2.0. Bundled fonts (Alata, Instrument Sans, Red Hat Mono) are SIL Open
Font License 1.1; their licences ship in `app/src/main/assets/licenses/`.
