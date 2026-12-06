# 🚑 Care Call — Emergency Medical Response & Dispatch Platform (Android)

![Kotlin](https://img.shields.io/badge/Kotlin-Native_Android-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean_Arch_+_MVVM-01007F?style=flat-square)
![DI](https://img.shields.io/badge/DI-Dagger_Hilt_(KSP)-0D1565?style=flat-square)
![Maps](https://img.shields.io/badge/Maps-Google_Maps_+_OSRM-4285F4?style=flat-square&logo=googlemaps&logoColor=white)
![Localization](https://img.shields.io/badge/UI-AR_/_EN_•_Dark_/_Light-029B17?style=flat-square)

<p align="center">
  <img src="docs/screenshots/care-call-showcase.png" alt="Care Call Emergency Dispatch Showcase" width="100%" />
</p>

**Care Call** is a comprehensive **Graduation Project** Android emergency healthcare dispatch platform designed to bridge the critical time gap between **patients, ambulance units, hospitals, blood banks, and on-call doctors**. Engineered with **Kotlin**, **Clean Architecture + MVVM**, **Dagger Hilt**, **Retrofit + OkHttp**, **Google Maps + OSRM real-time routing**, and **367 source files across 45 XML layouts**.

---

## ✨ Key Features

- **Role-Based Access Control (RBAC):** Dedicated authenticated workflows and dashboards for **Admin**, **Ambulance Drivers**, **Doctors**, **Hospitals**, and **Patients/Person Services**.
- **Real-Time Location & OSRM Routing:** Live GPS tracking via Google Play Services Location + Google Maps + **OSRM** shortest-route calculation and ETA display.
- **Hospital Capacity & Blood Bank CRUD:** Full create/read/update/delete workflows for **Blood Bank units** (`add_blood_dialog_sheet`, `edit_blood_dialog_sheet`), **ICU / Emergency Rooms** (`add_room_dialog_sheet`, `edit_room_dialog_sheet`), and **NICU nurseries**.
- **Seamless UX:** Animated transitions with **Lottie**, circular medical profiles, swipe actions, custom status dialogs, **Arabic / English** localization, and **Dark / Light** theme support.

---

## 🏗️ Architecture & Tech Stack (`367 Kotlin/Java Files`, `45 Layouts`)

```mermaid
flowchart LR
    UI["UI Layer\n(Role Fragments, Nav SafeArgs, Lottie)"] --> VM["ViewModels\n(LiveData + Coroutines)"]
    VM --> Domain["Domain Layer\n(UseCases, Repo Contracts, Models)"]
    Domain --> Data["Data Layer\n(Repo Impls, Mappers, Retrofit + OkHttp)"]
    Data --> External["REST Backend • Google Maps • OSRM"]
    Hilt["Dagger Hilt DI (KSP)"] -.-> UI
    Hilt -.-> VM
    Hilt -.-> Data
```

| Layer | Technologies |
|---|---|
| **Language & Platform** | Kotlin, Android SDK 35, XML ViewBinding, Navigation Component + SafeArgs |
| **Architecture & DI** | Clean Architecture, MVVM, LiveData, Kotlin Coroutines, **Dagger Hilt (KSP)** |
| **Networking & Maps** | Retrofit 2, Gson Converter, OkHttp Logging Interceptor, Google Maps SDK, Play Services Location, OSRM |
| **UI Components** | Material Design, Lottie Animations, CircleImageView, SwipeLayout |

---

## 📂 Project Structure

```text
app/src/main/java/com/example/carecallapp/
├── data/
│   ├── api/           # Retrofit REST endpoints
│   ├── mappers/       # DTO <-> Domain mappers
│   ├── model/         # Auth & PersonService models
│   └── repository/    # Repository implementations & ViewModels
├── domain/
│   ├── di/            # Dagger Hilt dependency injection modules
│   ├── model/         # Auth, Hospital, PersonService domain models
│   ├── repository/    # Repository interfaces
│   └── use_cases/     # Encapsulated business logic use cases
└── ui/
    ├── auth/          # Login & multi-role registration
    └── roles/         # Admin, Ambulance, Doctor, Hospital, Patient screens
```

---

## 🚀 Setup & Configuration

1. Clone the repository and open in **Android Studio**.
2. Create a `secrets.properties` file in the project root (git-ignored) and add your Maps API key:
   ```properties
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY
   ```
3. Sync Gradle and run on an Android device or emulator (API 24+).

---

## 👨‍💻 Author
**Osama Abdelnabi Rushdi** — Mobile App Developer  
[GitHub](https://github.com/Osama-Abdel-Nabi-Rushdi) • [Portfolio](https://osama-abdel-nabi-rushdi.github.io) • [osamaabdelnabi242@gmail.com](mailto:osamaabdelnabi242@gmail.com)

