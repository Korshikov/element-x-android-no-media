# Element X no media

This experimental fork is based on Element X Android v26.11.1, adapted to the fork's `develop` branch at `c8418f4e`. It allows photo messages and audio/video calls while restricting recorded media playback. It is not a verified security boundary or parental-control solution.

## Allowed and restricted features

- Photo messages and stickers can be displayed. New photo attachments can only be captured with the camera. The composer does not register gallery, file or video-capture pickers; keyboard media insertion is disabled. Android sharing accepts plain text only and rejects attached URIs. Profile and room avatar menus also offer camera capture and removal only; existing-photo selection is disabled.
- Incoming and outgoing audio/video calls use the upstream call paths. Camera permission and WebView camera permission handling are restored, including QR scanning.
- The room media gallery remains hidden and its navigation callback is disabled.
- Video, voice-message and audio-file playback is blocked for both historical and new messages. The restriction has no timestamp cutoff. Non-image items are removed from timeline galleries and the shared media viewer; local attachment previews also refuse non-image playback.
- The sender accepts only processed images, including image-only multi-attachment messages. Video/audio attachments, voice-message recording and ordinary files remain disabled. The attachment menu offers photo capture without existing-image selection, video recording or arbitrary-file selection.
- The launcher label still ends in `no media`. The release application ID remains `com.korshikov.elementx.nomedia`, separate from official Element X, with a separate OAuth redirect scheme. Generic Matrix links can offer an app chooser.

The app does not enforce restrictions in other applications or on the homeserver. Verify forwarding, sharing, cached content, mixed attachments and both call implementations on the actual device.

## Build and install

Use JDK 21, Android SDK Platform 37.1 and Build Tools 37.0.0. Install Git LFS and fetch the test assets before running the unit tests.

For the Google push release, put the Firebase Android configuration in ignored `app/google-services.json`. Set `NO_MEDIA_PUSH_GATEWAY_URL` to your HTTPS Matrix push gateway endpoint. Set `NO_MEDIA_SIGNING_PROPERTIES` to a private Java properties file containing `storeFile` (an absolute keystore path), `keyAlias`, `storePassword` and `keyPassword`, then run:

```sh
./gradlew :app:assembleGplayRelease
```

Release tasks require an explicitly configured private signing key. Keep the keystore and its password backed up separately from source control; losing them prevents updates of existing installations. Never fall back to the public upstream debug key. Upstream Firebase client settings have been removed. Keep gateway deployment instructions and Firebase project identifiers in private documentation.

Use the `arm64-v8a` APK under `app/build/outputs/apk/gplay/release/` for the intended Redmi after checking its ABI. It can coexist with the official app, but it installs separately from the previous `io.element.android.x.debug` test APK: sign in and verify the new Matrix session before removing the old one. Do not assume chat encryption keys move automatically.

## Validation and device acceptance

The camera-only update passed 152 targeted checks without failures or skips: composer presenter 82, share handler/sender 8, image-only sender 5, and profile/room avatar presenters 57. The preceding photo/call update passed 182 targeted checks across media upload, timeline mapping, the shared viewer, composer handling and call routing, with 9 skipped and no failures.

The signed ARM64 release `26.11.1-nomedia.3` built successfully with critical release lint. Its package/version, existing release certificate, alignment, camera/microphone permissions, text-only share filters and externally supplied push configuration were verified. It can update the previous release APK. These checks do not replace real-device camera/call verification. Photo capture uses the upstream external camera intent.

On the phone, test receiving photos and sending a newly captured photo, including the camera permission prompt. Verify that the attachment menu cannot open the photo/video picker, files or video recording, keyboard media cannot be inserted, Android sharing offers this app for text only, and profile/room avatar menus cannot open the gallery. Check that video/audio/voice messages cannot play from old or new history, fullscreen image browsing or the room media gallery. Test QR sign-in and incoming/outgoing audio/video calls in both call implementations, including a locked screen and Family Link School time. Verify notifications after the update.

## Updating the fork

Fetch a newer upstream release, merge it into the customization branch, resolve conflicts, and repeat the build, tests and device checklist. Check the SDK requirements and the media sender, timeline, sharing, gallery and call entry points after every update. The current restrictions are maintained as changes to the upstream app and may need adaptation when upstream code changes.
