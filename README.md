# 🐉 SaiyanMode

## Overview

SaiyanMode is a **modern Android fitness tracking application** built using **Kotlin and Jetpack Compose**, designed to help users track workouts, monitor progress, and build consistent training habits. The app focuses on a clean, high-performance UI with modular architecture and scalable components suitable for real-world production use.

It includes workout tracking, history logging, progress monitoring, notifications, and a structured navigation system designed for extensibility.

---

## 🚀 Tech Stack

* **Language:** Kotlin
* **UI:** Jetpack Compose
* **Architecture:** MVVM (Model–View–ViewModel)
* **State Management:** StateFlow / LiveData (depending on implementation)
* **Navigation:** Jetpack Navigation Compose
* **Asynchronous Programming:** Kotlin Coroutines
* **Storage:** Room Database (local persistence)
* **IDE:** Android Studio
* **Build Tool:** Gradle (Kotlin DSL or Groovy)

---

## ⚡ Features

### 🏋️ Workout System

* Create and manage workouts
* Active workout tracking screen
* Structured exercise sessions

### 📊 Progress Tracking

* Visual progress monitoring
* Workout history screen
* Performance tracking over time

### 🔔 Notifications

* Workout reminders
* Notification permission handling

### 🧭 Navigation & UI

* Bottom navigation bar
* Custom top bar (Saiyan-themed UI components)
* Reusable UI components:

  * PrimaryButton
  * SaiyanCard
  * Themed screens and layouts

### ⚙️ Settings

* App configuration options
* User preferences management

---

## 🧱 Architecture

SaiyanMode follows a **modular MVVM architecture**:

```
UI Layer (Jetpack Compose Screens)
        ↓
ViewModel Layer (State + Logic)
        ↓
Domain Layer (Business Logic)
        ↓
Data Layer (Repositories + Room DB)
```

### Key Design Principles

* Separation of concerns
* Stateless UI components where possible
* Reactive state updates using Flow/LiveData
* Scalable screen-based architecture

---

## 📁 Project Structure

```
SaiyanModeApp/
│
├── app/
│   ├── ui/
│   │   ├── screens/
│   │   │   ├── ActiveWorkoutScreen.kt
│   │   │   ├── WorkoutHistoryScreen.kt
│   │   │   ├── ProgressScreen.kt
│   │   │   ├── SettingsScreen.kt
│   │   │   ├── NotificationPermissionScreen.kt
│   │   │
│   │   ├── components/
│   │   │   ├── SaiyanTopBar.kt
│   │   │   ├── BottomNavBar.kt
│   │   │   ├── PrimaryButton.kt
│   │   │   ├── SaiyanCard.kt
│   │
│   ├── viewmodel/
│   ├── data/
│   │   ├── repository/
│   │   ├── local/
│   │   ├── model/
│   │
│   ├── navigation/
│   ├── MainActivity.kt
```

---

## 🛠️ Installation & Setup

### 1. Clone the repository

```bash
git clone https://github.com/elijahcprog/SaiyanModeApp.git
cd SaiyanModeApp
```

### 2. Open in Android Studio

* Open Android Studio
* Select **“Open an Existing Project”**
* Choose the cloned folder

### 3. Sync dependencies

```bash
./gradlew build
```

### 4. Run the app

* Connect an emulator or Android device
* Click **Run ▶**

---

## 📱 Usage

Once installed:

1. Launch the app
2. Create or start an active workout session
3. Track exercises in real time
4. View progress in the Progress screen
5. Review past sessions in Workout History
6. Configure preferences in Settings

---

## 🧪 Planned Improvements

* Cloud sync (Firebase / backend API)
* Social workout sharing
* Advanced analytics dashboard
* AI-generated workout recommendations
* Gamification system (levels, XP, achievements)
* Offline-first data optimisation improvements

---

## 🤝 Contributing

Contributions are welcome.

### Workflow:

1. Fork repository
2. Create feature branch:

   ```bash
   git checkout -b feature/your-feature
   ```
3. Commit changes:

   ```bash
   git commit -m "Add feature"
   ```
4. Push branch:

   ```bash
   git push origin feature/your-feature
   ```
5. Open a Pull Request

---

## 📄 License

This project is licensed under the **MIT License** — free to use, modify, and distribute.

---

## 👤 Author

**Elijah C**
Computer Science Student | Android Developer
Focus: Mobile development, AI systems, and cybersecurity

* make this **more “FAANG-level” polished (shorter, sharper, recruiter-optimized)**
* or convert it into a **GitHub profile README with badges, screenshots, and GIF demo sections**
* or generate a **release-ready version with CI/CD + GitHub Actions section**
