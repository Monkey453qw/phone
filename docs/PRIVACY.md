# Privacy

`phone` is designed so that there is nothing to collect and nowhere to send it.

## The one-line version

The app has no network permission. Not "network is disabled" — the permission
is not in the manifest, and `app/src/test/kotlin/.../ManifestTest.kt` plus a
CI grep fail the build if `android.permission.INTERNET` ever appears.

## What is read, and where it stays

| Data | Why | Where it goes |
| --- | --- | --- |
| Contacts (name, number) | T9 search on the keypad | Process memory while the keypad is open |
| SIM account labels | Show which line a call uses | Process memory |
| Call-log entries (0.2.0) | Recents list | Read on screen, not stored by this app |
| Settings (theme, tones, haptics) | Remember your choices | App-private `SharedPreferences` |
| Diagnostics | Debug vendor-specific call issues | `Downloads/`, only when you tap Export |

No contact, number or log entry is written to disk by `phone`. No analytics, no
crash reporting, no remote config, no ads, no "usage improvement" programme.

## Backups

`android:allowBackup` is on with a rule that copies **only**
`SharedPreferences` (theme, tones, haptics). Contacts and call data are never
part of a backup because the app does not own them.

## Permissions

| Permission | Needed for | If you refuse |
| --- | --- | --- |
| `READ_CONTACTS` | Name search while dialling | You can still dial digits |
| `READ_PHONE_STATE` | Carrier voicemail number, SIM state | Voicemail long-press explains it is unavailable |
| `CALL_PHONE` | Starting the call without a second tap | The system dialer opens prefilled |

`READ_CALL_LOG` and `POST_NOTIFICATIONS` arrive in 0.2.0 with Recents and the
in-call notification. Nothing else will be requested.

## Vendor skins

Funtouch OS, MIUI and One UI add their own app-level switches (autostart,
background activity, "display pop-up windows while running in background").
Those are permissions in practice. When you enable them you extend what the app
may do while in the background, but `phone` still has no way to transmit
anything: no socket, no permission, no code path.

## Verifying

```bash
# No network permission in the merged manifest
./gradlew :app:processDebugMainManifest
grep -R "android.permission.INTERNET" app/src app/build/intermediates/merged_manifest || echo "clean"

# What the APK actually asks for
aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk
```
