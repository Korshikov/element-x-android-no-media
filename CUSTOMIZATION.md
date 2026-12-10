# Element X no media

This experimental fork started from Element X Android v26.11.1 and was adapted to the fork’s `develop` branch at `c8418f4e`. It is intended for text chat and audio calls while reducing access to media. It is not a verified security boundary or parental-control solution: do not rely on it to block all media until the paths below have been tested on the actual device.

## Changes and trade-offs

- Hides media events in the timeline and the room media gallery.
- Disables the app's media sender, including ordinary files and voice messages, and removes attachment and voice-recording controls.
- Rejects video call entry points and removes the camera permission. This also disables QR-code scanning.
- Adds `no media` to the launcher name. The release application ID is `com.korshikov.elementx.nomedia`, separate from official Element X. OAuth redirect schemes are also separate; upstream Element HTTPS app-link claiming is disabled. Generic Matrix links can still offer an app chooser.

These changes do not prove that previews, forwarding, share intents, notifications, cached content, or either call implementation are fully restricted. Audio calls also remain unverified.

## Build and install

Use JDK 21, Android SDK Platform 37.1 and Build Tools 37.0.0. Install Git LFS and fetch the test assets before running the unit tests.

For the Google push release, put the Firebase Android configuration in ignored `app/google-services.json`. Set `NO_MEDIA_PUSH_GATEWAY_URL` to your HTTPS Matrix push gateway endpoint. Set `NO_MEDIA_SIGNING_PROPERTIES` to a private Java properties file containing `storeFile` (an absolute keystore path), `keyAlias`, `storePassword` and `keyPassword`, then run:

```sh
./gradlew :app:assembleGplayRelease
```

Release tasks require an explicitly configured private signing key. Keep the keystore and its password backed up separately from source control; losing them prevents updates of existing installations. Never fall back to the public upstream debug key. Upstream Firebase client settings have been removed. Keep gateway deployment instructions and Firebase project identifiers in private documentation.

Use the `arm64-v8a` APK under `app/build/outputs/apk/gplay/release/` for the intended Redmi after checking its ABI. It can coexist with the official app, but it installs separately from the previous `io.element.android.x.debug` test APK: sign in and verify the new Matrix session before removing the old one. Do not assume chat encryption keys move automatically.

The earlier F-Droid debug build succeeded, and its media-upload unit tests passed 38 tests with 9 skipped. These results predate the Firebase/identity migration. The independent Gplay release build, release lint, APK alignment and private certificate verification passed. All 373 Firebase/Matrix push unit tests passed. Generated and packaged Firebase resources were checked against the owner project; upstream Firebase resources are absent. The F-Droid Google Services task was verified to skip. Actual notification delivery remains unverified on the phone. F-Droid remains available using `assembleFdroidRelease` and requires an external UnifiedPush distributor such as ntfy.

## Device acceptance checklist

On the target phone, check sign-in, text messaging, incoming and outgoing audio calls, and incoming images, video and voice messages. Check previews, forwarded messages, Android sharing, room gallery, both call implementations, and attempts to send files and media. Record results and any paths that still expose media before relying on the restrictions.

## Updating the fork

Fetch a newer upstream release, merge it into the customization branch, resolve conflicts, and repeat the build, tests and device checklist. Check the SDK requirements and the media sender, timeline, sharing, gallery and call entry points after every update. The current restrictions are maintained as changes to the upstream app and may need adaptation when upstream code changes.
