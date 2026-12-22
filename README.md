# College Queue Tracker

An Android application for viewing and updating queue conditions at common places around a college campus. Students can check the reported queue length and estimated waiting time before visiting a campus facility, while contributors can add places and submit queue updates.

## Features

- **Campus place directory** — browse places such as food courts, canteens, the library, Xerox shops, offices and bus stops.
- **Search and category filters** — find places by name and narrow the list by category.
- **Queue status at a glance** — view the reported number of people in the queue, estimated waiting time, open counters and queue level (Low, Medium or High).
- **Add a place** — submit a place with its category, description, average service time and opening hours. Duplicate place names are checked.
- **Update queue information** — submit the current queue length, number of open counters, remarks and contributor name. The app calculates a waiting-time estimate and queue status.
- **Place details** — view descriptions, operating hours, service-time information and the latest update details.
- **Student profile** — view the current profile and contribution count, switch/sign in through the available profile flow, sign out to guest, and reset sample place data.
- **Local data storage** — Room provides local persistence so the app can display and update data locally.
- **Cloud data sync** — Firebase Authentication and Cloud Firestore are integrated for user profiles and place data. When Firebase is unavailable, repository operations can fall back to local-only storage.
- **Sample campus data** — sample places are seeded when the local database is empty.

## Technology Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| Architecture | ViewModel, Repository pattern, Kotlin Flow |
| Local database | Room |
| Cloud backend | Firebase Cloud Firestore |
| Authentication integration | Firebase Authentication |
| Build system | Gradle Kotlin DSL, Version Catalog, KSP |
| Tests | JUnit, AndroidX Test, Espresso |

## Project Structure

```text
College_Queue_Tracker/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/collegequeue/
│   │   │   │   ├── data/
│   │   │   │   │   ├── firebase/       # Firebase service and sync
│   │   │   │   │   ├── local/          # Room database, entities and DAOs
│   │   │   │   │   ├── model/          # Place, queue and user models
│   │   │   │   │   └── repository/     # Queue repository
│   │   │   │   ├── navigation/         # App navigation destinations
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/     # Reusable Compose components
│   │   │   │   │   └── screens/        # Home, auth, add, detail, update, profile
│   │   │   │   ├── utils/              # Queue calculations and sample data
│   │   │   │   └── viewmodel/          # Screen ViewModels
│   │   │   └── res/                    # Android resources and themes
│   │   ├── test/                       # Unit tests
│   │   └── androidTest/                # Instrumented tests
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml              # Dependency versions
├── firestore.rules
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Queue Calculation

Queue level is derived from the number of people waiting:

| Queue length | Status |
|---:|---|
| 0–5 | Low |
| 6–15 | Medium |
| More than 15 | High |

The estimated waiting time is calculated in minutes using:

```text
estimated waiting time =
    (queue length × average service time per person)
    ÷ number of open counters
```

The implementation uses at least one open counter and at least one minute of service time in the calculation to avoid division by zero and invalid values.

## Getting Started

### Requirements

- Android Studio
- Android SDK (the project is configured with compile SDK 35 and minimum SDK 24)
- A compatible JDK/Gradle environment

### 1. Clone the repository

```bash
git clone https://github.com/Shanmugamsv7/College_Queue_Tracker.git
cd College_Queue_Tracker
```

### 2. Open the project

Open the cloned folder in Android Studio and allow Gradle to sync and download the required dependencies.

### 3. Configure Firebase

The app integrates Firebase Authentication and Cloud Firestore.

1. Create or select a Firebase project.
2. Register an Android app using the application ID `com.example.collegequeue`.
3. Download the matching `google-services.json` and place it in the `app/` directory.
4. Enable and configure the Firebase services used by the app, including Cloud Firestore and the required Authentication provider(s).
5. Review and deploy the Firestore rules in `firestore.rules` for your own Firebase project.

Do not commit service-account private keys, admin SDK credentials, signing keys, or other secrets. The Firebase client configuration file is not a substitute for securing Firestore with correct rules and Firebase project restrictions.

### 4. Build and run

Select the app run configuration in Android Studio, choose an emulator or connected Android device, and run the application.

You can also build from the project root with the Gradle wrapper:

**Windows**
```bat
gradlew.bat assembleDebug
```

**macOS / Linux**
```bash
./gradlew assembleDebug
```

## Firebase and Data Notes

- Place records are stored locally with Room and synchronized with Cloud Firestore when Firebase is available.
- Firestore uses a `places` collection for campus place/queue records and a `users` collection for user profiles.
- The repository includes sample campus records for initial use.
- Review `firestore.rules` before deploying. The current rules allow public reads of place documents and restrict writes to authenticated users; user document reads require authentication. Adapt these rules to your institution's access and privacy requirements before production use.

## Testing

Run local unit tests:

**Windows**
```bat
gradlew.bat test
```

**macOS / Linux**
```bash
./gradlew test
```

Run Android instrumented tests from Android Studio or with:

**Windows**
```bat
gradlew.bat connectedAndroidTest
```

**macOS / Linux**
```bash
./gradlew connectedAndroidTest
```

## Current Project Configuration

- Application ID: `com.example.collegequeue`
- Minimum SDK: 24
- Compile SDK: 35
- Target SDK: 35
- Version: 1.0 (version code 1)
- Kotlin: 2.0.21
- Android Gradle Plugin: 8.8.2

---

Made for easier campus queue visibility and community-driven queue updates.
