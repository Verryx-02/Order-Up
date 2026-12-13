# Clients

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**            | **What it means for Order Up**                                               | **Required by** | **Tool** |
| ------ | ----------------------- | ---------------------------------------------------------------------------- | --------------- | -------- |
| **30** | Web app technology      | How the customer and staff web screens are built.                            | A, S            | React + TypeScript |
| **31** | Mobile platform         | Which phones the small-device app runs on.                                   | A, S            | Android only |
| **32** | Mobile app technology   | How the mobile app is built.                                                 | S               | Kotlin + Jetpack Compose |
| **33** | Mobile app distribution | How the installable package from the pipeline gets onto a phone or emulator. | S               | APK on GitHub Releases |

## 30. Web app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **React + TypeScript** | **Used by 41.5% of developers in the Stack Overflow 2026 survey, more than Angular, Vue or Vaadin; a single-page app in the browser that uses the same REST API as the mobile app. React's docs allow building without a framework when an app has constraints not well served by existing frameworks** | **Its own npm toolchain and build step, so a second ecosystem next to Java, and in our setup its own Docker image; the team has to adapt to JavaScript, TypeScript and React** |
| Next.js (React framework) | The first framework React recommends for new apps | Built for full-stack web applications; our backend is already the Spring application, so its server features would duplicate it |
| Thymeleaf + htmx | Stays in Java and Spring: a server-side Java template engine that Spring Boot configures automatically, with the templates inside the backend project, so web app and backend deploy as one | With htmx the server responds with HTML, not JSON, so the backend serves HTML for the web app besides the JSON API for the mobile app |
| Angular or Vue | Can use the same REST API as the mobile app: Angular has a client HTTP API for talking to the backend; Vue builds single-page apps like React | Less used than React, 16.0% and 17.2%; both need Node.js and npm, the same second ecosystem as React |
| Vaadin Flow | Whole interface written in Java | Not in the survey's list; its own browser-test tool, TestBench, needs a commercial subscription |

**Decision: React + TypeScript.** See [ADR 5001](../adr/tools/5001-react-typescript-web-app.md).

## 31. Mobile platform

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Android only** | **Named as the example in the shared requirements (p. 1); its development tools install on Windows, macOS or Linux** | **iPhone users are not served (not required)** |
| iOS, alone or together with Android | Reaches iPhone users | Xcode needs macOS; with both, two apps to build |

**Decision: Android only.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).

## 32. Mobile app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Kotlin + Jetpack Compose** | **Android's recommended modern toolkit for building native UI** | **No code shared with the React web app; the team has to adapt to Kotlin and Compose** |
| Flutter | Apps for several platforms from a single codebase | Written in Dart, a third language next to Java and TypeScript |
| React Native | Builds native Android apps using React, the same library as our web app | Android's own recommendation for native UI is Jetpack Compose |

**Decision: Kotlin + Jetpack Compose.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).

## 33. Mobile app distribution

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **APK attached to a GitHub Release** | **Releases are based on Git tags and can hold binary files, so each app version belongs to a release** | **Before installing, the phone must be set to allow apps from outside the Play Store** |
| APK as a workflow artifact only | Stored with each pipeline run and downloadable from there, without creating a release | Deleted automatically after 90 days by default |
| Firebase App Distribution | Testers get an email invitation and are notified of new builds | Needs a Firebase project with the app registered; one more external service |
| Google Play internal testing | Installation through the Play Store | US$25 one-time registration fee and identity verification |

**Decision: APK on GitHub Releases.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).
