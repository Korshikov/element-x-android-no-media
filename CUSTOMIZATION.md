# Element X no media

This experimental fork started from Element X Android v26.11.1 and was adapted to the fork’s `develop` branch at `c8418f4e` is intended for text chat and audio calls while reducing access to media. It is not a verified security boundary or parental-control solution: do not rely on it to block all media until the paths below have been tested on the actual device.

## Changes and trade-offs

- Hides media events in the timeline and the room media gallery.
- Disables the app's media sender, including ordinary files and voice messages, and removes attachment and voice-recording controls.
- Rejects video call entry points and removes the camera permission. This also disables QR-code scanning.
- Adds `no media` to the launcher name. The application ID is unchanged apart from upstream's build-type suffix; the debug build uses the upstream debug signing key. It can conflict with another build of the same application ID and cannot update an installation signed with a different key.

These changes do not prove that previews, forwarding, share intents, notifications, cached content, or either call implementation are fully restricted. Audio calls also remain unverified.

## Build and install

Use JDK 21, Android SDK Platform 37.1 and Build Tools 37.0.0. Install Git LFS and fetch the test assets before running the unit tests:

```sh
./gradlew :app:assembleFdroidDebug
```

The `:app:assembleFdroidDebug` build succeeded on macOS, and `:libraries:mediaupload:impl:testDebugUnitTest` passed 38 tests with 9 skipped after fetching Git LFS test assets. These checks do not replace testing on a phone.

The build produces ABI-specific APKs as well as a universal APK under `app/build/outputs/apk/fdroid/debug/`. For the intended Redmi 10C, select the `arm64-v8a` APK after confirming the device reports that ABI (`adb shell getprop ro.product.cpu.abilist`). The smaller ABI-specific APK reduces package size; it is not a device-specific performance tuning. The debug APK is for evaluation, uses a publicly available debug signing key, and is not a production release. This build packaged some native libraries without stripping debug symbols, so its size has not been fully optimized.

## Device acceptance checklist

On the target phone, check sign-in, text messaging, incoming and outgoing audio calls, and incoming images, video and voice messages. Check previews, forwarded messages, Android sharing, room gallery, both call implementations, and attempts to send files and media. Record results and any paths that still expose media before relying on the restrictions.

## Updating the fork

Fetch a newer upstream release, merge it into the customization branch, resolve conflicts, and repeat the build, tests and device checklist. Check the SDK requirements and the media sender, timeline, sharing, gallery and call entry points after every update. The current restrictions are maintained as changes to the upstream app and may need adaptation when upstream code changes.
