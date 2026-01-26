# Basic Planner 🏋️‍♂️

**Data Intelligence, Paperless Freedom.**

Basic Planner is a high-performance Android application developed for advanced bodybuilders and powerlifters. It bridges the gap between the simplicity of a paper notebook and the analytical power of modern data science.

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-orange)
![Database](https://img.shields.io/badge/Database-Room/SQLite-blue)

## 📌 Project Vision
Most fitness apps are either too rigid, cluttered with animations, or hidden behind paywalls. **Basic Planner** is built for those who treat training as an engineering problem:
* **Total Freedom**: Design custom progression cycles (RPE, % of 1RM, Tempo) that adapt to your specific methodology.
* **Zero Fluff**: A clean, efficient interface designed for raw productivity in the gym. No distractions, just performance.
* **Actionable Insights**: Transform workout logs into concrete statistics (Total Volume, Tonnage, PR Tracking) to pilot long-term progress.

---

## ⚡ Key Features

### 1. Cycle Architect
* **Advanced Periodization**: Create complex training blocks without the constraints of "pre-made" routines.
* **Intensity Mastery**: Built-in calculators for RPE (Rate of Perceived Exertion) and percentage-based loading.
* **Tempo Tracking**: Precisely log eccentric, isometric, and concentric phases for complete control over Time Under Tension (TUT).

### 2. The Tonnage Dashboard
* **Volume Analytics**: Real-time breakdown of total tonnage moved per session, per exercise, and per muscle group.
* **PR Vault**: Automatic tracking of personal records and calculated 1RM (One Rep Max) evolution.
* **Work Capacity Maps**: Visual charts showing the increase in workload tolerance over time.

### 3. Engineering for the Gym
* **Offline First**: No cloud dependency. Fast, local data storage for basement gyms with zero signal.
* **Hyper-Fast Entry**: Optimized UI for logging sets in seconds, ensuring you stay focused on your recovery.
* **Data Sovereignty**: Export your entire training history in CSV/JSON format for external analysis in Python or Excel.

---

## 🛠 Technical Stack & Architecture

Basic Planner follows modern Android development standards to ensure performance and reliability:

* **Language**: Kotlin (100% Native)
* **Architecture**: **MVVM** (Model-View-ViewModel) for clean separation of concerns.
* **Database**: **Room Persistence Library** (SQLite) for high-performance local data handling.
* **Asynchrony**: **Kotlin Coroutines & Flow** for reactive, non-blocking UI updates.
* **UI Components**: Material Design 3 for a modern, high-contrast interface.

---

## 📂 Repository Structure (Standard Android)

| Directory / File | Description |
| :--- | :--- |
| **`app/src/main/java/`** | Core Kotlin source code (UI, ViewModels, Repository, DAO). |
| **`app/src/main/res/`** | Layout resources, XML drawables, and UI themes. |
| **`app/build.gradle`** | Dependency management (Room, Coroutines, Lifecycle). |
| **`schemas/`** | SQL database schemas for version tracking and migrations. |

---

## 🚀 Roadmap & Status
The project is currently in its **first functional beta phase**. 

**Current Milestones:**
- [x] Core Logging Engine (Sets, Reps, RPE, Tempo)
- [x] Local SQLite Database integration
- [ ] **Adaptive Rest Timer**: Intelligent intervals based on set intensity.
- [ ] **AI-Assisted Deload**: Predictive logic to suggest deload phases based on performance plateaus.
- [ ] **Cloud Sync**: Optional end-to-end encrypted backup.

---

## 📱 Screenshots
<p align="center">
  <img src="1000000636.jpg" width="200">
  <img src="1000000637.jpg" width="200">
  <img src="1000000638.jpg" width="200">
  <img src="1000000639.jpg" width="200">
  <img src="1000000640.jpg" width="200">
  
</p>

*Developed by [Ton Nom/Pseudo]. Dedicated to those who believe performance is built on structure.*
