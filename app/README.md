# Android APK Packaging

This module packages the conversation analyzer into a minimal Android app.

## What the APK does
- accepts pasted chat text using `Speaker: message` lines
- runs the local analyzer on-device
- renders a 4-panel style report text output
- keeps the output non-diagnostic via guardrails in `analyzer-core`

## Download a built APK from GitHub Actions
1. Open the repository's **Actions** tab.
2. Run or open the **Build downloadable Android APK** workflow.
3. Open a successful workflow run.
4. Download the artifact named **`communication-dynamics-analyzer-debug-apk`**.
5. Extract the ZIP and install `app-debug.apk` on your Android device.

The workflow definition lives at `.github/workflows/android-apk.yml` and uploads the generated debug APK from `app/build/outputs/apk/debug/*.apk`.

## Build locally
From the repository root:

```bash
scripts/build-apk.sh
```

Fallback manual command:

```bash
JAVA_HOME=/root/.local/share/mise/installs/java/17.0.2 gradle :app:assembleDebug
```

Expected debug APK path after a successful local build:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Environment note
If the Android Gradle Plugin or Android SDK components cannot be downloaded in your environment, the project source is still ready to assemble once repository access to Google/Maven and SDK packages is available.
