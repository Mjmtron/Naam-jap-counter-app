# NaamJap Counter — Android App

A spiritual naam (mantra) counting app with streak tracking, milestones, trophy system, manual entry management, and sleep mode.

---

## Tech Stack

- **Language:** Kotlin 1.9.24
- **Architecture:** MVVM (ViewModel + LiveData + Room)
- **Min SDK:** 24 (Android 7.0) | **Target SDK:** 34 (Android 14)
- **AGP:** 8.1.4 | **Gradle:** 8.4 | **JVM:** 17

---

## Features

- ✅ **One-tap Naam counting** with AMOLED dark UI
- 🔥 **Streak tracking** — consecutive days with at least 1 naam
- 🎯 **Milestones** — alerts at 1K, 5K, 10K, 25K, 50K, 1L, 5L, 10L, 50L
- 🏆 **Trophies** — 9 unlockable trophies with a grid view
- ➕➖ **Manual entry dialogs** — add/subtract by NAAM or MALA (108) count, for today or yesterday
- 🌙 **Sleep mode** — dimmed full-screen overlay, tap anywhere to count
- 🏷️ **Custom naam label** — rename "Naam" to anything (Waheguru, Ram, etc.)
- 📊 **Progress bar** — tracks progress toward next mala (108)
- 📱 **AdMob banner** — test ads configured, replace unit IDs for production

---

## Setup Instructions

### 1. Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- Java 17

### 2. Open the Project
```
File → Open → select the NaamJapCounter folder
```

### 3. Sync Gradle
Android Studio will prompt to sync. Click **Sync Now**.

### 4. Set SDK path
Edit `local.properties`:
```
sdk.dir=/Users/YOUR_NAME/Library/Android/sdk   # macOS
sdk.dir=C\:\\Users\\YOUR_NAME\\AppData\\Local\\Android\\Sdk  # Windows
```

### 5. Run
Connect a device or start an emulator, then click **Run ▶**

---

## Project Structure

```
app/src/main/java/com/naamjap/counter/
├── data/
│   ├── db/           NaamDatabase.kt, DailyNaamDao.kt
│   ├── model/        DailyNaam.kt
│   └── repository/   NaamRepository.kt
├── ui/
│   ├── main/         MainActivity.kt
│   ├── settings/     SettingsActivity.kt, SettingsFragment.kt
│   ├── trophies/     TrophiesFragment.kt, TrophyAdapter.kt, Trophy.kt
│   └── dialogs/      AddEntryDialog.kt, SubtractEntryDialog.kt
├── utils/
│   ├── DateUtils.kt
│   ├── FormatUtils.kt
│   ├── MilestoneUtils.kt
│   └── PreferenceManager.kt
└── viewmodel/
    ├── MainViewModel.kt
    └── MainViewModelFactory.kt
```

---

## Production Checklist (before publishing)

- [ ] Replace AdMob App ID in `AndroidManifest.xml` with your real App ID
- [ ] Replace test banner unit ID `ca-app-pub-3940256099942544/6300978111` with your real unit ID
- [ ] Set `versionCode` and `versionName` in `app/build.gradle`
- [ ] Enable ProGuard (`minifyEnabled true`) for release builds
- [ ] Generate a signed APK / AAB for Play Store upload

---

## Milestone Values

| Count   | Label |
|---------|-------|
| 1,000   | 1K    |
| 5,000   | 5K    |
| 10,000  | 10K   |
| 25,000  | 25K   |
| 50,000  | 50K   |
| 1,00,000 | 1L   |
| 5,00,000 | 5L   |
| 10,00,000 | 10L |
| 5,00,00,000 | 5Cr |

---

## Trophy List

| Trophy | Required |
|--------|----------|
| 🌱 First Step | 100 |
| 🙏 Devoted | 1,000 |
| ⭐ Seeker | 5,000 |
| 🔥 Committed | 10,000 |
| 💫 Dedicated | 25,000 |
| 🌟 Devoted Soul | 50,000 |
| 🏆 Naam Champion | 1,00,000 |
| 👑 Grand Master | 5,00,000 |
| 🕉️ Enlightened | 10,00,000 |
