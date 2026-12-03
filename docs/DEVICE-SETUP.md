# Device setup — iQOO Z5 5G / Funtouch OS 13

Funtouch is aggressive about background apps and its own permission layer sits
on top of Android's. Follow this list the first time you install `phone`; skip a
step and a symptom appears in the last column.

## 1. Install the APK

1. Download the APK on the phone (Downloads or Telegram/Drive).
2. When Chrome/Files asks, allow installing unknown apps for that app only.
3. Install. Keep the stock Phone app for now — 0.1.0 does not implement
   `InCallService`.

## 2. Grant runtime permissions

Open `phone` → the keypad shows *Enable contact search* under the dialled
number, or use the dock → Settings.

| Permission | Where | Symptom if refused |
| --- | --- | --- |
| Contacts | Inline prompt or Settings → Permissions | No T9 names; digits still work |
| Phone | Settings → Permissions → Place calls | System dialer opens with the number filled |
| Phone state (optional) | Settings → Permissions | Voicemail long-press reports no number |

## 3. Battery and background (needed from 0.2.0)

Funtouch kills background services after ~10 minutes. For the in-call service
to receive calls:

1. *Settings → Battery → Background power consumption management → phone* →
   **Don't restrict**.
2. *iManager → App manager → Autostart → phone* → allow.
3. *Settings → Apps → phone → Battery → Unrestricted*.
4. Recents → long-press `phone` → lock (padlock) so "clear all" spares it.

Verify: Settings → Readiness shows **Battery optimisation: Ready**. The in-app
button opens the system list; Funtouch may show a second confirmation.

## 4. Notifications and full-screen calls

1. *Settings → Apps → phone → Notifications* → allow, and set *Incoming calls*
   to **Urgent / Sound**.
2. *Settings → Apps → phone → Display pop-up windows while running in
   background* → allow. Funtouch hides this under *Special app access*.
3. Android 14+: *Settings → Apps → Special app access → Manage full screen
   intents → phone* → allow.
4. Lock screen: *Settings → Lock screen → Notifications* → show sensitive
   content is your choice; `phone` does not require it.

Without 2 and 3, an incoming call only appears as a heads-up banner or waits
until unlock — the classic Funtouch symptom.

## 5. Default dialer (0.2.0 only)

Do **not** set the role on 0.1.0. Once 0.2.0 is installed:

1. Open `phone` → Settings → **Set as default Phone**.
2. Funtouch may show *"This app hasn't been tested"* — choose **Set anyway**.
3. If the dialog never appears, use *Settings → Apps → Default apps → Phone →
   phone*. Some Funtouch builds require the app to be opened once from the app
   drawer first.
4. Roll back any time: *Settings → Apps → Default apps → Phone → Phone* (stock).

## 6. Dual SIM

`phone` lists both accounts from Telecom. Per-call SIM choice in the dialer
arrives with the in-call screen (0.2.0). Until then the system dialer handles
the SIM picker after handoff.

## Known vendor behaviour

| Symptom | Cause | Fix |
| --- | --- | --- |
| App not ringing, missed-call notification arrives instead | background restriction | step 3 |
| Incoming call screen only after unlock | full-screen intent / pop-up switch | step 4.2–4.3 |
| Role dialog instantly dismissed | Funtouch role suppressor | step 5.3 fallback |
| Diagnostics export fails | Downloads provider busy | retry, or *Copy report* |
| Call connects but no audio | dual-SIM VoLTE quirk | toggle VoLTE for that SIM, retest with stock app |

## Sending a useful bug report

Settings → Diagnostics → **Export report to Downloads**. Attach
`phone-diagnostics-*.txt`. It contains Android version, model, permission state,
SIM labels and the in-app log — no phone numbers and no contacts.
