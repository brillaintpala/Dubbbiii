# Dubbbiii — Android AI Video Dubber

Native Android app foundation for a local-first video player and AI dubbing workflow.

## Current MVP
- Kotlin + Jetpack Compose interface.
- Select and play local video files with Media3 ExoPlayer.
- Persisted playback preference toggles.
- GitHub Actions builds a debug APK on pushes and publishes it to a GitHub Release when a version tag (`v*`) is pushed.

## Planned stages
1. Player, file library and settings.
2. Timestamped transcription and subtitle import/export.
3. NVIDIA-hosted AI through a secure backend proxy.
4. Offline model management and local inference.
5. Dubbed audio generation and synchronization.

**This initial APK does not yet perform AI transcription, translation, or speech generation.** API secrets must never be embedded in an APK; use a backend proxy for NVIDIA API calls. Offline inference requires compatible models and sufficient device resources.

## Build
Requires JDK 17 and Gradle 8.9+:
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

Push a tag such as `v0.1.0` to trigger a GitHub Release with the APK attached. Manual workflow runs also upload an Actions artifact.

Only process media you are authorized to download or use. Do not bypass DRM or access controls.
