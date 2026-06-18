# Wear OS Local Video Player — Project Brief

## What this is
A minimal Wear OS app that plays **local video files** on a Galaxy Watch 4, with one
specific behavior: video is visible when you glance at the watch, but when the screen
times out the **audio keeps playing** (screen-off background audio), and when you wake
the watch the **video re-attaches** at the current position. Audio plays out the
**watch's built-in speaker** (intentional — see Decisions). No streaming, no catalog,
no codec breadth — files are pre-converted on a PC and copied to the watch.

This file is the source of truth for the design. It exists because the decisions below
are easy to get subtly wrong from a blank start. Read it before changing anything.

## Target & constraints
- **Device:** Samsung Galaxy Watch 4 (Exynos W920, dual Cortex-A55, ~396–450 px round screen).
- **OS:** One UI 6 Watch = **Wear OS 5** (Android 14). We are **deliberately NOT updating
  to One UI 8 Watch / Wear OS 6** — it regressed battery/performance on this watch and the
  update is irreversible. Build and test against Wear OS 5.
- Hardware video decode only. **Battery is the primary constraint.**

## Locked decisions (do not silently change)
1. **Plain Media3 ExoPlayer, NOT Horologist's media3-backend wrapper.** Horologist deliberately
   blocks playback until a Bluetooth device is connected (it guards against the tinny watch
   speaker). We *want* the speaker, so that guard is wrong for us.
2. **Audio → watch speaker, on purpose.** Default ExoPlayer output with no BT connected is the
   speaker. Do not add speaker-guarding.
3. **Background = audio-only, not video.** A video surface is destroyed when the screen sleeps;
   nothing can render to a dark screen. "Background playback" here means audio continues and the
   video re-attaches on wake.
4. **Disable the video track while the screen is dark.** On screen-off, disable the video track via
   `TrackSelectionParameters` so only audio decodes (saves battery); re-enable on screen-on. This
   is the key optimization.
5. **Foreground `MediaSessionService`** keeps playback alive with the screen off and gives system
   media controls.
6. **SDK levels:** `compileSdk 35`, `minSdk 30` (runs on any Wear OS 3+), **`targetSdk 34`**. Keep
   targetSdk at 34 so the app retains Android-14-era foreground-service / background behavior even
   if the watch is ever moved to Wear OS 6 — this avoids the stricter Android-16 FGS rules. (It's a
   sideloaded app, so there's no Play Store targetSdk requirement.)
7. **Input file format (pre-converted on PC):** H.264 (AVC) Baseline/Main, ~400p or lower, low
   bitrate, **AAC-LC mono ~64 kbps**, MP4 container. This is the *one* target — H.264 has guaranteed
   hardware decode on the W920; the watch speaker is mono so stereo is wasted. Avoid HEVC / VP9 /
   AV1 (HW decode unreliable or absent → software decode → battery + heat).

### ffmpeg export recipe (reference)
```
ffmpeg -i input.mkv -vf scale=-2:400 -c:v libx264 -profile:v baseline \
  -b:v 400k -c:a aac -ac 1 -b:a 64k -movflags +faststart clip.mp4
```

## Architecture
- **`PlayerHolder`** — app-scoped single `ExoPlayer` instance (media `AudioAttributes`, audio focus
  on). Single source of truth for the player.
- **`PlaybackService : MediaSessionService`** — wraps `PlayerHolder`'s player in a `MediaSession`;
  provides the foreground service + media notification + system controls. Owns session lifecycle.
- **`MainActivity`** (Compose for Wear) — starts the service, loads a local file as a `MediaItem`,
  hosts `VideoScreen`, and registers a screen ON/OFF receiver that toggles the video track.
- **`VideoScreen`** — full-screen `AndroidView(SurfaceView)`; `SurfaceHolder.Callback` attaches the
  surface to the player on `surfaceCreated` and clears it on `surfaceDestroyed`.

**Why direct-to-player (not a `MediaController`) for the UI→surface path:** everything is one process,
and a remote `MediaController` doesn't cleanly carry a video surface across the binder. The session is
used for foreground / notification / system-controls; the UI talks to the same `ExoPlayer` instance
directly for the surface.

## What's in this skeleton
- `app/src/main/AndroidManifest.xml` — watch feature, FGS + media permissions, launcher activity,
  `MediaSessionService` declaration.
- `app/src/main/java/com/example/wearvideo/` — `PlayerHolder.kt`, `PlaybackService.kt`,
  `MainActivity.kt`, `VideoScreen.kt`.
- `app/build.gradle.kts` — **reference dependency list + SDK levels** (align versions with the
  IDE-generated project / latest stable).
- `app/src/main/res/values/strings.xml`.

## First tasks for Claude Code
1. **Scaffold a real Gradle project.** Create a standard Wear OS project (Android Studio → New Project
   → Wear OS → *No Activity*, package `com.example.wearvideo`), or `gradle init`, so you get a correct
   **gradle wrapper**, root `build.gradle.kts`, `settings.gradle.kts`, a version catalog, and proper
   Compose/Kotlin plugin alignment (Kotlin 2.0+ uses the Compose compiler Gradle plugin). Do **not**
   hand-roll the wrapper.
2. Drop these source files into `app/src/main/...` and merge the dependency list from the reference
   `app/build.gradle.kts`.
3. **Verify/bump library versions to latest stable** — Media3, Wear Compose, activity-compose.
   (Versions in the reference file are placeholders; resolve against the actual build.)
4. `./gradlew :app:assembleDebug`, fix compile errors, iterate.
5. Run on a **Wear OS 5 emulator** first (Device Manager → Wear OS Small Round, API 34), then sideload
   to the watch.

## Build/run happens on the user's machine (not inside Claude Code)
- Android Studio with a Wear OS system image (API 34) installed.
- Watch 4 in developer mode with wireless debugging on:
  ```
  adb connect <watch-ip>:<port>
  adb -s <watch> install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- Push a test clip into the app's external files dir (no storage permission needed):
  ```
  adb -s <watch> push clip.mp4 /sdcard/Android/data/com.example.wearvideo/files/clip.mp4
  ```
  (Launch the app once first if the directory doesn't exist yet.)

## Open decisions / TODO (flagged, not yet final)
- **Player lifecycle ownership.** The skeleton releases conservatively. Decide whether the player lives
  with the service or the app, and release it exactly once. Don't leave the Activity holding a released
  player.
- **Runtime `POST_NOTIFICATIONS`** (API 33+) for the media notification — add the Wear runtime request.
- **File picking.** The skeleton hardcodes one filename (`clip.mp4`). Later: list files in the external
  files dir and add a minimal Wear picker.
- Confirm the screen ON/OFF receiver vs a lifecycle observer behaves as intended on the watch (ambient
  mode edge cases).
