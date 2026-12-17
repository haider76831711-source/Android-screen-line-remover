Display Line Remover — Android overlay prototype 0.1

Phone target: Android 8.0+ devices
Root: Not required

Features:
- Vertical or horizontal overlay
- Adjustable position, width and opacity
- Black, white, green, orange and pink masks
- Start and stop controls
- Runtime overlay-permission guidance

Technical limitation:
An Android app cannot access or repair a physical AMOLED panel fault. This app
only places a manual transparent mask over the screen. It does not detect or
automatically repair broken pixels or panel lines.

Build:
1. Open this folder in Android Studio.
2. Run Gradle sync.
3. Build > Build APK(s).
4. Install app/build/outputs/apk/debug/app-debug.apk.
5. Grant "Draw over other apps" permission.
