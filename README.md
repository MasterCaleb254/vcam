# VCam - Android Virtual Camera

VCam is a powerful Android application that allows you to inject video from various sources (files, RTMP streams, or screen capture) into a virtual camera. It features a high-performance OpenGL rendering engine for simultaneous preview and injection.

## 🚀 Features

*   **Video Injection**: Select any video file from your device to use as a camera source.
*   **RTMP Streaming**: Stream live video from an RTMP URL directly into apps.
*   **Screen Capture**: Mirror your device's screen into the virtual camera in real-time.
*   **Floating Preview**: A draggable window to see exactly what is being injected.
*   **OpenGL Powered**: Low-latency frame distribution using OpenGL ES 2.0.

## 🛠️ How to Use

1.  **Select a Source**: Open the app and choose between **Video File**, **RTMP Stream**, or **Screen Capture**.
2.  **Configure Settings**: If using RTMP, go to the **Settings** tab and enter your stream URL.
3.  **Start Injection**: Tap the desired source card. The app will start as a background service.
4.  **Toggle Preview**: Turn on the **Show Floating Preview** switch to see the live feed in a draggable window.
5.  **Stop**: Use the **Stop Injection** button to stop the service and release resources.

## 🏗️ How to Build

### Prerequisites
*   Android Studio (Iguana or newer recommended)
*   JDK 17
*   Android SDK 34 (Android 14)

### Steps
1.  Clone the repository.
2.  Open the project in Android Studio.
3.  Wait for Gradle to sync.
4.  Click **Run** (Shift + F10) to deploy to your device or emulator.

Alternatively, use the terminal:
```bash
./gradlew assembleDebug
```

## ⚠️ Important Notes
*   **Overlay Permission**: The Floating Preview requires "Display over other apps" permission.
*   **Media Projection**: Screen capture requires a one-time permission prompt from the system.
*   **Virtual Injection**: The current version uses a mock injection layer. For actual injection into third-party apps, root-level hooks or the Android 14 Virtual Camera API integration is required.

## 📜 License
MIT License - Feel free to use and modify for your own projects!
