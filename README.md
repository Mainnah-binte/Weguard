# WeGuard — Women's Safety, Tracking & Emergency Assistance

WeGuard is an Android application project developed to support personal safety through trusted connections, location sharing, journey monitoring, and emergency assistance.

## Features

- User registration, login, logout, and password reset with Firebase Authentication
- Trusted contacts and connected people
- Permission management for location, journey, SOS, and safety alerts
- Live location sharing with connected people
- Current location and location search using Geoapify with a Leaflet-based map
- Journey creation and journey status monitoring
- SOS alerts and SOS history
- Safety-related notifications
- Unsafe-place reporting and unsafe-zone management
- Admin screens for managing users, connections, and unsafe zones
- Fake-call screen

> Feature availability and behaviour depend on Firebase configuration and the permissions granted on the Android device.

## Tech stack

- Kotlin
- Android Studio
- Jetpack Compose / Material 3
- Firebase Authentication
- Cloud Firestore
- Google Play Services Location
- Geoapify
- Leaflet

## Project structure

```text
WGuard/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/WGuard/
│   │   │   ├── data/
│   │   │   ├── ui/screens/
│   │   │   ├── ui/theme/
│   │   │   └── viewmodel/
│   │   └── res/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── gradlew.bat
```

## Requirements

- Android Studio with a compatible Android Gradle Plugin / Kotlin toolchain
- JDK 11
- Android SDK (the project is configured with `minSdk 24` and `targetSdk 37`)
- A Firebase project with Authentication and Cloud Firestore enabled
- A Geoapify API key

##  Download & Install (APK)
Want to test the app directly without setting up the source code? 

 **[Download Latest APK (WeGuard v1.0)](https://github.com/Mainnah-binte/Weguard/releases/download/v1.0/WeGuard.apk)**

1. Open the link above and download the `.apk` file from the **Assets** section.
2. Install it on your Android device (enable **"Install from unknown sources"** if prompted).
3. Grant necessary permissions (Location, Notification, Call/SMS, Camera) when asked.


## Setup

### 1. Clone the repository

```bash
git clone https://github.com/Mainnah-binte/WeGuard.git
cd WeGuard
```

### 2. Configure Firebase

1. Create or select a Firebase project.
2. Register an Android app using this exact package name: `com.example.WGuard`.
3. Enable the Firebase products used by the app, including **Authentication** and **Cloud Firestore**.
4. Download the Android `google-services.json` file from Firebase.
5. Put it in:

```text
app/google-services.json
```

This file is intentionally not included in this repository. Do not commit private service configuration or credentials.

### 3. Configure Geoapify

1. Create an API key in your Geoapify account.
2. Copy `local.properties.example` to `local.properties`.
3. Replace the placeholder:

```properties
GEOAPIFY_API_KEY=YOUR_GEOAPIFY_API_KEY
```

Android Studio normally creates the Android SDK path in `local.properties`; if it does not, add the correct `sdk.dir` for your computer.

### 4. Open and run

1. Open the repository folder in Android Studio.
2. Allow Gradle sync to finish.
3. Connect an Android device or start an emulator.
4. Run the `app` configuration.

## Permissions

Depending on the feature being used, WeGuard may request location, notification, phone-call, SMS, or camera permissions. Grant only the permissions needed for the feature testing.

## Security notes

- `google-services.json` and `local.properties` are excluded from Git.
- Do not commit API keys, passwords, signing keys, or real user data.
- Configure Firebase Authentication, Firestore security rules, and API-key restrictions before deploying or sharing a production build.
- A key embedded in an Android app can be extracted from the application package. Restrict the Geoapify key by allowed APIs and application usage where supported; use server-side mediation for sensitive operations.
- This repository is a student project and should not be treated as a certified emergency-response service.

## Author & Copyright

Developed by Mothmainnah Ali (© 2026). All rights reserved.
