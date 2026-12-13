# 5002. Build the mobile app for Android with Kotlin and Jetpack Compose, delivered through GitHub Releases

- Status: accepted
- Date: 2026-12-13
- Categories: [#31 Mobile platform](../../tech-stack/05-clients.md#31-mobile-platform), [#32 Mobile app technology](../../tech-stack/05-clients.md#32-mobile-app-technology), [#33 Mobile app distribution](../../tech-stack/05-clients.md#33-mobile-app-distribution)

## Context

We must choose which phones the mobile app runs on, how it is built, and how its install file reaches a phone or an emulator (a simulated phone on the computer).
The three are decided together, because the platform decides both the technology and the type of install file.

- Shared requirements: "Implement a web application and a separate small-device application, such as Android, supported by a shared backend." (p. 1), and the pipeline must produce "an installable device-app package" (p. 2), which "is installed on a device or emulator and connects to the containerized backend." (p. 2). So we need one mobile app, and the pipeline must deliver its install file.
- What matters most: one mobile app that meets the requirement with as little extra work as possible, and a versioned install file that the pipeline produces.
- Dependencies: the web app technology ([ADR 5001](5001-react-typescript-web-app.md), React) and the API style (category 14 in [02-backend-architecture.md](../../tech-stack/02-backend-architecture.md), proposed REST). Proposals in other sections, such as mobile tests (ADR 6004) and secrets (ADR 7001), depend on this choice and must follow it.

## Decision

We build only an Android app, in Kotlin with Jetpack Compose, and the pipeline attaches the APK (the Android install file) to a GitHub Release.
Android, because the requirement asks for one app and names Android as the example; iOS would need macOS for Xcode.
Kotlin with Compose, because Android recommends Compose for native UI; React Native would let us reuse React from the web app, but it is not Android's own recommendation.
GitHub Release, because each app version stays attached to its release tag. The other distribution options each lose for one reason: a workflow artifact is deleted after 90 days by default, Firebase App Distribution needs a Firebase project, and Google Play internal testing needs a US$25 registration fee and identity verification.

## Alternatives considered

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **31: Android only** | **Named as the example in the shared requirements (p. 1); its development tools install on Windows, macOS or Linux** | **iPhone users are not served (not required)** |
| 31: iOS, alone or together with Android | Reaches iPhone users | Xcode needs macOS; with both, two apps to build |
| **32: Kotlin + Jetpack Compose** | **Android's recommended modern toolkit for building native UI** | **No code shared with the React web app; the team has to adapt to Kotlin and Compose** |
| 32: Flutter | Apps for several platforms from a single codebase | Written in Dart, a third language next to Java and TypeScript |
| 32: React Native | Builds native Android apps using React, the same library as our web app | Android's own recommendation for native UI is Jetpack Compose |
| **33: APK attached to a GitHub Release** | **Releases are based on Git tags and can hold binary files, so each app version belongs to a release** | **Before installing, the phone must be set to allow apps from outside the Play Store** |
| 33: APK as a workflow artifact only | Stored with each pipeline run and downloadable from there, without creating a release | Deleted automatically after 90 days by default |
| 33: Firebase App Distribution | Testers get an email invitation and are notified of new builds | Needs a Firebase project with the app registered; one more external service |
| 33: Google Play internal testing | Installation through the Play Store | US$25 one-time registration fee and identity verification |

## Consequences

- iPhone users are not served; adding iOS later needs a new ADR.
- The team has to adapt to Kotlin and Jetpack Compose.
