# Architecture

One activity, one activity tree, no navigation library. The app is small enough
that `Crossfade` over a sealed destination is the whole router, and that keeps
the dependency surface (and the APK) boring.

```
MainActivity
 └─ PhoneTheme (colour / type / shape / extra roles)
     └─ PhoneApp
         ├─ Crossfade(destination)
         │    ├─ KeypadScreen
         │    └─ SettingsScreen
         └─ PhoneDock (only over the keypad)
```

## Layers

### `core/` — platform, no Compose

| File | Responsibility |
| --- | --- |
| `PhoneNumber` | digit extraction, E.164-ish normalisation (last 10 digits), T9 mapping, display formatting, duration formatting, URI sanitising |
| `ContactsDirectory` | one-shot `ContactsContract` read with dedupe, T9/digit ranking, exact match |
| `CallLauncher` | emergency detection, `ACTION_CALL` vs `ACTION_DIAL`, structured result |
| `SimAccounts` | `TelecomManager.callCapablePhoneAccounts` with labels |
| `SettingsStore` | Compose snapshot state mirrored to `SharedPreferences` |
| `TonePlayer` | `ToneGenerator` DTMF, lazily created, released with the screen |
| `DeviceReport` | plain-text diagnostics, MediaStore export to Downloads |
| `PermissionChecks` | thin `checkSelfPermission` wrapper |
| `LogBuffer` | 250-line in-memory ring for diagnostics |

`core/` imports Android classes but never Compose, so the pure parts are unit
tested on the JVM and the rest stays trivially reviewable.

### `ui/theme/`

Material 3 `ColorScheme`, `Typography`, `Shapes`, plus a `CompositionLocal`
for the success role Material does not define. `PhoneTheme` picks the scheme
and exposes `PhoneTheme.extra.success`.

### `ui/components/`

`TactileButton` is the workhorse: it measures press state through
`MutableInteractionSource`, scales to 0.95, and swaps a raised surface (shadow +
light-to-shade border) for a pressed one (inner gradient stroke + tint). The
same file holds `TactileCard`, `TactileSwitch` and `TactileSegmented`. `Bits.kt`
has status pills, section labels and dividers.

### `ui/screens/`

Screens own their state: the keypad keeps the dial string in
`rememberSaveable`, contacts in `produceState` on `Dispatchers.IO`, and derived
suggestions in `remember`. Settings reads permissions and system state on every
`ON_RESUME` because the user grants them in another app.

## State and threading

- No ViewModel yet: a single activity, no process-scoped state, no navigation
  back stack to preserve. If 0.2.0's in-call screen needs state that outlives
  the activity, it will get a `ViewModel` then, not before.
- Contacts are read once per grant and cached in composition memory. A content
  observer arrives with the Contacts tab.
- Every disk or content-resolver call is on `Dispatchers.IO`.
- `TonePlayer` is created in composition and released in `DisposableEffect`.

## Failure behaviour

Every platform call that can throw (Telecom, MediaStore, RoleManager, package
manager) is wrapped in `runCatching` and degrades visibly: a toast, a status
pill or a diagnostics line. Nothing crashes on a missing SIM, a missing dialer
or a vendor-removed settings activity.

## Why no Hilt / no Retrofit / no Room

- No network, so no HTTP stack.
- Settings are six keys; `SharedPreferences` is the right size.
- Contacts and call log belong to the platform; copying them into Room would
  create a second source of truth and a privacy surface.
- Hilt would add a code generator and startup cost for one graph node.

## Testing

- JVM unit tests cover `PhoneNumber` (normalisation, T9, formatting, durations)
  and the manifest (no `INTERNET`).
- Screenshot tests via Roborazzi are planned for 0.2.0, once the in-call screen
  exists and the set of screens stops moving weekly.
- Manual device matrix: iQOO Z5 5G / Funtouch 13 (primary), Pixel / Android 14,
  and an Android 16 emulator for edge-to-edge and predictive back.
