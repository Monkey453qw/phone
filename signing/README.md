# Release signing

`phone-release.jks` is the project's long-lived release key. It is committed,
with its passwords in `keystore.properties`, so that:

- every release from this repository verifies against the same certificate,
- users can update in place instead of uninstalling,
- anyone can rebuild a byte-comparable signed APK from the same tag.

The key is not a secret and grants no privilege beyond "can sign an update for
this app". The app has no `INTERNET` permission, no privileged access and no
valuable stored data.

Never install a `phone` APK from outside this repository's Releases page.
Compare the SHA-256 published with each release.

Fingerprint (SHA-256):

    keytool -list -v -keystore signing/phone-release.jks -storepass phone-release-key | grep SHA256

If the key must ever be rotated, the release notes will say so and the update
will require a manual uninstall first.
