# Rifat Ultimate Customizer

Initial Android app with two requested features:

- **Video Live Wallpaper:** select a video using Android's document picker and play it as a looping live wallpaper. Uses Android `WallpaperService` and `MediaPlayer`; long videos are streamed by the media framework rather than loaded fully into memory.
- **Custom Control Center preview:** customize the colors and shapes of tiles in the app's own preview panel.

## Platform limitation

Ordinary Android apps cannot arbitrarily restyle every tile in the manufacturer's real Quick Settings panel. This initial build offers a customizable in-app panel preview, not a replacement for system Quick Settings. Device-specific Lock Screen support varies. Android may pause wallpaper playback when it is not visible or to save power.

## Build

Open in Android Studio and run `:app:assembleDebug`, or push to `main` / manually run the GitHub Actions workflow. The generated APK is uploaded as `Rifat-Ultimate-Customizer-debug-apk`.

## API keys

No external API key is required for these two features.
