# ULTRON Assistant

**Your Personal AI. Your Phone. Your Control.**

An open-source Android assistant project. The first milestone is a small, privacy-conscious Android app with a push-to-talk voice prototype. Always-on wake-word detection, AI conversations, and device automation will be added in later milestones.

## Current status

- [x] Android project skeleton
- [x] Basic voice input using Android's speech-recognition service
- [x] Spoken response using Android TextToSpeech
- [ ] Local "Hey Ultron" wake-word detection
- [ ] AI conversation backend
- [ ] User-approved phone actions and automation
- [ ] Release APK testing on Android 11+ devices

> **Important:** This starter is not an always-listening assistant yet. Voice recognition starts only after the user taps the microphone button. Android speech recognition may use the device's configured recognition provider and may require an internet connection. We will add an explicit foreground microphone service and a locally running wake-word detector in a later milestone.

## Requirements

- Android 11 (API 30) or newer
- Android Studio with Android SDK 35
- JDK 17

## Build

1. Open this folder in Android Studio.
2. Allow Gradle sync to finish.
3. Connect an Android phone with USB debugging enabled, or use an emulator.
4. Press **Run**.

To build a debug APK from a terminal, install Gradle 8.9 and run:

```bash
gradle assembleDebug
```

Android Studio can also build the app after Gradle sync. This starter currently omits the Gradle wrapper scripts; we can add a wrapper in the next setup step.

The APK will be at:

`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions

The included workflow builds a debug APK on pushes and pull requests and makes it available as a workflow artifact. It does not publish a signed production APK. A release APK should be signed securely; never commit signing keys or passwords.

## Privacy and permissions

The app asks for microphone permission only when the user starts voice input. Before each voice session, it displays a notice that the Android speech-recognition provider may process audio outside this app. This starter does not secretly record audio or run a background microphone service. A fully offline speech engine is required before claiming that speech recognition is entirely on-device.

## Contributing

Issues and pull requests are welcome. Please include device model, Android version, and steps to reproduce bugs.

## License

MIT. See [LICENSE](LICENSE).
