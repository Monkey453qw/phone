# Security policy

## Supported versions

Only the latest release receives fixes. Preview builds are development
snapshots and are not supported.

| Version | Supported |
| ------- | --------- |
| 0.1.x   | Yes       |

## Reporting a vulnerability

Please **do not** open a public issue for a security problem. Use GitHub's
private reporting: *Security → Advisories → Report a vulnerability* on
<https://github.com/Monkey453qw/phone/security/advisories/new>.

Include:

- affected version and Android version,
- steps to reproduce,
- the diagnostics report from *Settings → Diagnostics → Export*, if the issue
  is permission- or telecom-related,
- what an attacker gains.

You can expect an acknowledgement within seven days and a fix or a written
explanation within thirty. Please give the project a chance to ship a fix
before publishing details.

## Threat model

`phone` is a local dialer:

- It has no `INTERNET` permission, so it cannot exfiltrate contacts, call logs
  or diagnostics. CI fails the build if the permission appears.
- It stores settings in app-private `SharedPreferences`; there is no database,
  no cache of call audio and no cloud backup of contacts.
- Diagnostics files are written to `Downloads/` only when the user taps
  *Export*, and contain device/permission state plus an in-app log — never
  contact names or phone numbers.
- Call audio is handled by the platform Telecom stack, not by this app.

Out of scope: a rooted device, a malicious app with the same privileges,
physical access to an unlocked phone, and vendor skins that ignore Android
permission boundaries.

## Release signing

Release APKs are signed with a project key committed in `signing/`. This is
deliberate: it lets anyone verify that two releases came from the same source
tree and lets existing installs update in place without uninstalling.

The trade-off is that the key is public. Do not trust a `phone` APK from any
source other than this repository's Releases page, and compare the SHA-256
checksum published with each release. If the key ever needs to rotate, the
release notes will say so and you will have to uninstall before installing the
new build.
