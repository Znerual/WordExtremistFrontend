# Word Extremist (Android)

Android client of a two-player word game. The server is in the WordExtremistBackend repository and
must be running; its Readme describes the setup.

## Build and test

Needs the Android SDK (compileSdk 35) and JDK 17 or 21; the Gradle version used here does not run
on JDK 25. Point Gradle to the SDK with `ANDROID_HOME` or a `local.properties` file.

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Backend address

Set it as a Gradle property, in `gradle.properties`, `~/.gradle/gradle.properties` or with `-P`:

| Property | Used for | Default |
| --- | --- | --- |
| `wordextremist.debugBaseUrl` | debug builds | `http://10.0.2.2:8000/`, the development machine as seen from the emulator |
| `wordextremist.releaseBaseUrl` | release builds | none; an `https://` address is required |

For a phone in the same network, use the address of the development machine:

```bash
./gradlew installDebug -Pwordextremist.debugBaseUrl=http://192.168.1.100:8000/
```

The server's `STATIC_FILES_BASE_URL` must use the same address, or profile pictures do not load.

## Accounts

There is no sign-up. On first start the app registers a random ID and password and keeps them on the
device. Uninstalling the app or clearing its data loses the account.

## Testing with two emulators

List the available virtual devices:

```bash
emulator -list-avds
```

Start two of them, each in its own terminal:

```bash
emulator -avd Medium_Phone_30 -port 5554
emulator -avd Small_Phone_30 -port 5556
```
