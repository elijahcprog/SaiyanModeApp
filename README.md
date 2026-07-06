# 🐉 SaiyanMode

A modern Android fitness tracking app built with **Kotlin** and **Jetpack Compose** — track workouts, monitor progress, and build consistent training habits with a clean, performant UI.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green.svg)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

---

## Overview

SaiyanMode helps users log workouts, track progress over time, and stay consistent with their training. It's built with a modular MVVM architecture designed to scale as new features are added — with an emphasis on clean UI, reactive state, and reusable components.

## Screenshots

<!-- Add screenshots or a demo GIF here, e.g.: -->
<!-- <p align="center"><img src="docs/screenshots/home.png" width="250" /></p> -->

## Features

**Workout System**
- Create and manage workouts
- Active workout tracking screen
- Structured exercise sessions

**Progress Tracking**
- Visual progress monitoring
- Workout history log
- Performance trends over time

**Notifications**
- Workout reminders
- Notification permission handling

**Navigation & UI**
- Bottom navigation bar
- Custom Saiyan-themed top bar
- Reusable components: `PrimaryButton`, `SaiyanCard`

**Settings**
- App configuration and user preferences

## Tech Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM |
| State | StateFlow / LiveData |
| Navigation | Jetpack Navigation Compose |
| Concurrency | Kotlin Coroutines |
| Persistence | Room Database |
| Build | Gradle (Kotlin DSL) |

## Architecture

```
UI (Compose Screens) → ViewModel (State + Logic) → Domain (Business Logic) → Data (Repositories + Room DB)
```

Key principles: separation of concerns, stateless UI where possible, reactive state via Flow/LiveData, and a scalable screen-based structure.

## Project Structure

```
SaiyanModeApp/
└── app/
    ├── ui/
    │   ├── screens/
    │   │   ├── ActiveWorkoutScreen.kt
    │   │   ├── WorkoutHistoryScreen.kt
    │   │   ├── ProgressScreen.kt
    │   │   ├── SettingsScreen.kt
    │   │   └── NotificationPermissionScreen.kt
    │   └── components/
    │       ├── SaiyanTopBar.kt
    │       ├── BottomNavBar.kt
    │       ├── PrimaryButton.kt
    │       └── SaiyanCard.kt
    ├── viewmodel/
    ├── data/
    │   ├── repository/
    │   ├── local/
    │   └── model/
    ├── navigation/
    └── MainActivity.kt
```

## Getting Started

```bash
git clone https://github.com/elijahcprog/SaiyanModeApp.git
cd SaiyanModeApp
./gradlew build
```

Open in Android Studio, connect an emulator or device, and hit **Run ▶**.

## Usage

1. Launch the app
2. Start an active workout session
3. Track exercises in real time
4. Review progress in the Progress screen
5. Browse past sessions in Workout History
6. Configure preferences in Settings

## Roadmap

- [ ] Cloud sync (Firebase / backend API)
- [ ] Social workout sharing
- [ ] Advanced analytics dashboard
- [ ] AI-generated workout recommendations
- [ ] Gamification (XP, levels, achievements)
- [ ] Offline-first optimizations

## Contributing

Contributions are welcome — fork the repo, create a feature branch, and open a PR:

```bash
git checkout -b feature/your-feature
git commit -m "Add feature"
git push origin feature/your-feature
```

## License

MIT — free to use, modify, and distribute.

## Author

**Elijah C**

Computer Science Student | Software Developer

Focus: Mobile development, AI Systems, Cybersecurity
