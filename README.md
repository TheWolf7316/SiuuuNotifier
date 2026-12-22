# SIUUUUU Notifier (Android Studio Project)

A real Kotlin + Jetpack Compose starter project that floats a **16-bit pixel-art Ronaldo** celebration right on top of your clock beside the battery whenever a message arrives (WhatsApp, SMS, Telegram, Instagram, Messenger).

## How to Run in Android Studio
1. Unzip `SiuuuNotifier-Android-Project.zip` and open the `SiuuuNotifier` folder in **Android Studio**.
2. Wait for Gradle Sync to finish, then connect your Android phone (or start an emulator) and press **Run ▶**.
3. Inside the app:
   - Tap **Allow Display Over Other Apps**.
   - Tap **Enable Notification Access** and toggle on **SIUUUUU Notifier**.
   - Pick a kit (`Portugal`, `White #7`, or `Yellow #7`), optionally select your own **SIUUU MP3/WAV** clip, and tap **TEST SIUUUUU! OVERLAY**.

## Adding a Built-In Sound Clip
Drop an audio file named `siuuu.mp3` into `app/src/main/res/raw/siuuu.mp3` and the app will play it automatically instead of the spoken fallback.
