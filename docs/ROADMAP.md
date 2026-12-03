# Roadmap

Milestones are ordered so the app is never worse than the stock dialer for a
basic task. Each one ends with a green CI run and an installable APK.

## 0.1.0 — Keypad preview (shipped)

- Design system, theme, tactile components.
- Keypad with T9 search, DTMF, haptics, voicemail and `+` shortcuts.
- Call handoff to the system dialer (direct call with `CALL_PHONE`).
- Settings: theme, tones, haptics, permissions, SIMs, readiness checks.
- Diagnostics export to `Downloads/`.
- CI + release workflow, unit tests, licence viewer.

Not in this build, by design: default-dialer role, `InCallService`, Recents,
Contacts tab. Requesting the dialer role without a working in-call screen would
leave incoming calls unanswerable, so the role waits for 0.2.0.

## 0.2.0 — Real dialer

- Recents from `CallLog`: grouped by contact, type icons, time, count, tap to
  call back, long-press for details.
- Contacts tab: favourites, A–Z list, per-contact sheet with call/SMS actions.
- `RoleManager.ROLE_DIALER` request with an explanation screen and a clean
  fallback if the user declines.
- `InCallService` + in-call UI: answer, decline, hang up, mute, speaker,
  keypad (DTMF), hold, swap, dual-SIM answering.
- Incoming-call notification with `fullScreenIntent`, lock-screen visibility and
  a ringing state that survives process death.
- Missed-call notifications with callback.
- `READ_CALL_LOG`, `ANSWER_PHONE_CALLS`, `POST_NOTIFICATIONS` permissions.

## 0.3.0 — Polish

- Voicemail tab: carrier voicemail number only, no transcription.
- Speed dial, blocked numbers, per-SIM defaults.
- Contact editing via `ContactsContract` intents.
- Predictive back, large-screen and landscape layouts, TalkBack pass.
- Roborazzi screenshots regenerated on every release and published in
  `docs/screenshots/`.

## Explicitly out of scope

- Call recording (blocked for third-party apps on modern Android; vendor
  implementations are privileged).
- Video calling, RCS, SIP accounts.
- Google spam database, caller-ID lookup, any network feature.
- Voicemail transcription.
- In-app updates (would need `INTERNET`); updates ship as GitHub Releases.
