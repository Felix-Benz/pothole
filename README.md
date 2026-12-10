# Pothole

Pothole is an Android application that allows citizens to report, track, and verify neighborhood road hazards and potholes.

## Features
- **Report Issues**: Submit new hazard reports with descriptions, locations, and optional photos.
- **Confirm & Vote**: Verify existing reports and vote on repair progress (*Repair In Progress*, *Resolved*).
- **Earn Rewards**: Earn XP and level up for helping your community.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM with Coroutines & StateFlow

## How to Run
1. Install Android Studio
Download it from developer.android.com/studio if you don't have it yet.

2. Get the code

Open Android Studio and click Get from VCS (or File → New → Project from Version Control).
Paste the GitHub repo URL and click Clone.
Alternatively, download the repo as a ZIP from GitHub, unzip it, and use File → Open to select the folder.

3. Sync Gradle

Android Studio usually prompts you automatically. If not, click File → Sync Project with Gradle Files.
Wait for it to finish downloading dependencies (the first time can take a few minutes).

4. Pick a device

Emulator: Go to Tools → Device Manager → Create Device, choose a phone (e.g., Pixel), and pick a system image with API 24 or higher.
Real phone: Enable Developer Options and USB Debugging on your phone, then plug it in via USB.

5. Run

Select your device in the toolbar dropdown at the top.
Click the green Run ▶ button.
