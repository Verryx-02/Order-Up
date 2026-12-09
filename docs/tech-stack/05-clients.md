# Clients

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**            | **What it means for Order Up**                                               | **Required by** | **Tool** |
| ------ | ----------------------- | ---------------------------------------------------------------------------- | --------------- | -------- |
| **30** | Web app technology      | How the customer and staff web screens are built.                            | A, S            |          |
| **31** | Mobile platform         | Which phones the small-device app runs on.                                   | A, S            |          |
| **32** | Mobile app technology   | How the mobile app is built.                                                 | S               |          |
| **33** | Mobile app distribution | How the installable package from the pipeline gets onto a phone or emulator. | S               |          |

## 30. Web app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Thymeleaf + htmx (pages built by the backend) | Stays in Java and Spring; web and backend deploy as one; simple security; straightforward browser tests | The backend serves both HTML pages and a JSON API for the app; less "app-like" feel |
| React + TypeScript (separate single-page app) | Rich interactivity; one JSON API for both clients; huge ecosystem | A second ecosystem (Node.js, npm); its own build and container; JavaScript, TypeScript and React to learn |
| Angular or Vue | Same model as React; Angular is very structured, Vue gentle to learn | Same second ecosystem as React |
| Vaadin Flow (web UI written in Java) | Whole interface in Java | Browser tests are harder (web components); niche; some testing tools are commercial |

## 31. Mobile platform

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Android only | The assignment's example; emulator runs on Windows and on Linux CI runners; the app file can be shared freely | iPhone users excluded (not required) |
| iOS | — | Needs a Mac with Xcode; macOS CI runners are expensive; an Apple developer account to install on devices |
| Both | Wider reach | Double work, plus all the iOS issues |

## 32. Mobile app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| Kotlin + Jetpack Compose (native) | Official Android way; best tooling and testing; clearly "a separate application" | No code shared with the web app; Kotlin and Compose to learn |
| Flutter | Could add iOS later from the same code; good tooling | A new language (Dart) and a third ecosystem |
| React Native | JavaScript/TypeScript like a React web app | Native build problems; another toolchain |
| Capacitor (web app inside an Android shell) | Reuses React web components | The teachers must accept it as a separate app; feels like a website |
| Kotlin Multiplatform | Shares code with a future iOS app | Unneeded when only Android is built |

## 33. Mobile app distribution

The requirement is an installable package produced by the pipeline, installed on a device or emulator.

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| APK attached to a GitHub Release by the pipeline | Free; ties each app version to a release (traceability) | Installing needs "unknown sources" enabled on the phone |
| Firebase App Distribution | Testers are notified and install easily | Google account and Firebase project; extra set-up |
| Google Play internal testing | Real store experience | One-time developer registration fee and review; more than the course needs |
