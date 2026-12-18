# Building Viboard

## Build and check

The project uses the Android SDK command-line tools directly, with no Gradle project or third-party runtime dependencies. Install Bash, JDK 17 or newer, `zip` and the Android SDK. Set `JAVA_HOME` and `ANDROID_HOME` to the corresponding installation directories. If both SDK variables are set, `ANDROID_SDK_ROOT` takes precedence.

With the Android SDK command-line tools on your PATH, run

```bash
sdkmanager "platforms;android-36" "build-tools;36.1.0" "platform-tools"
bash scripts/build-apk.sh --check
```

The script packages the license files and third-party notices in the APK, then verifies the signature and ZIP alignment of `build/viboard-debug.apk`. The `--check` option also compiles and runs the JVM probes under `probes/`. Omit it for an APK-only build. The probes are excluded from the APK. A local debug key is generated in `.debug/` on the first build.

The [CI workflow](../.github/workflows/android.yml) pins Temurin 21.0.11+10, Android 36 and Build Tools 36.1.0. The local script prefers these SDK packages. If either is missing, it looks for a newer stable platform or the newest installed stable Build Tools with the required executables. Set `ANDROID_COMPILE_SDK` (36 or higher) and `ANDROID_BUILD_TOOLS_VERSION` to select specific installed versions. The target SDK stays at 36.

## Sign a release

Keep the distribution keystore outside the checkout and back it up securely. Supply its absolute path in `VIBOARD_KEYSTORE` and the signing alias in `VIBOARD_KEY_ALIAS`. Provide `VIBOARD_STORE_PASSWORD` through your secret store. If the private key uses a different password, also set `VIBOARD_KEY_PASSWORD`.

```bash
VIBOARD_VERSION_CODE=2 VIBOARD_VERSION_NAME=0.1.0 bash scripts/build-apk.sh --release
```

This runs the checks, signs `build/viboard-release.apk` and verifies the result. Missing signing credentials stop the build. Keep the same signing key and increase the version code for each published update. An APK signed by the distribution key cannot update a debug installation signed by a different key.

## Install a debug build

Enable USB debugging, connect the Android phone and approve the computer.

```bash
adb install -r build/viboard-debug.apk
```

Keep the local debug key to install later development builds over this one.
A fresh clone can generate a different key, which Android will reject for an update.
Uninstalling the previous app removes its settings. Do not put a keystore in Git.

## Check on hardware

The JVM probes and emulator can check logic and rendering. To verify Bluetooth input,
pair a phone with a real computer and use a blank document. Confirm that the mic
shortcut reaches the desktop dictation app, that the trackball moves the pointer,
and that click, drag, release and Enter reach the intended window. Disconnect
and reconnect, then check for stuck keys or buttons.

See the [English guide](../README.md) or [中文使用说明](../README.zh-CN.md) for pairing.
