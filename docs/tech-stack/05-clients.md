# Clients

[Back to the index](README.md). "Required by" codes are explained there.

| **#**  | **Category**            | **What it means for Order Up**                                               | **Required by** | **Tool** |
| ------ | ----------------------- | ---------------------------------------------------------------------------- | --------------- | -------- |
| **30** | Web app technology      | How the customer and staff web screens are built.                            | A, S            | Thymeleaf + htmx |
| **31** | Mobile platform         | Which phones the small-device app runs on.                                   | A, S            | Android only |
| **32** | Mobile app technology   | How the mobile app is built.                                                 | S               | Kotlin + Jetpack Compose |
| **33** | Mobile app distribution | How the installable package from the pipeline gets onto a phone or emulator. | S               | APK on GitHub Releases |

## 30. Web app technology

| Option | Advantages | Disadvantages |
|---|---|---|
| **Thymeleaf + htmx** | **Stays in Java and Spring. Spring Boot configures Thymeleaf automatically, with the templates inside the backend project, so the web app and backend deploy as one. No separate frontend build process is needed.** | **With htmx, the server responds with HTML, so the backend serves HTML for the web app besides the JSON API for the mobile app.** |
| React + TypeScript | A single-page app in the browser that uses the same REST API as the mobile app. | In our proposed setup, it requires a separate npm build, frontend unit tests and coverage reporting, a separate Docker image and additional CSRF configuration. The team has no previous experience with React. |
| Angular or Vue | Both can use the same REST API as the mobile app. | Typical setups introduce a separate frontend build process. |
| Next.js (React framework) | One of the frameworks React recommends for new apps. | Built for full-stack web applications. Our backend is already the Spring application, so we do not need its additional server-side features. |
| Vaadin Flow | The whole interface can be written in Java. | Depends on Vaadin-specific UI components. Its own browser testing tool, TestBench, requires a commercial licence. |

**Decision: Thymeleaf + htmx.** See [ADR 5001](../adr/tools/5001-thymeleaf-htmx-web-app.md).

## 31. Mobile platform

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Android only** | **Named as the example in the shared requirements (p. 1); its development tools install on Windows, macOS or Linux** | **iPhone users are not served (not required)** |
| iOS, alone or together with Android | Reaches iPhone users | Xcode needs macOS; with both, two apps to build |

**Decision: Android only.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).

## 32. Mobile app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Kotlin + Jetpack Compose** | **Android's recommended modern toolkit for building native UI** | **The team has to adapt to Kotlin and Compose** |
| Flutter | Apps for several platforms from a single codebase | Requires Dart in addition to Java |
| React Native | Builds native Android apps using React | Introduces Node.js as an additional development dependency |

**Decision: Kotlin + Jetpack Compose.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).

## 33. Mobile app distribution

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **APK attached to a GitHub Release** | **Releases are based on Git tags and can hold binary files, so each app version belongs to a release** | **Before installing, the phone must be set to allow apps from outside the Play Store** |
| APK as a workflow artifact only | Stored with each pipeline run and downloadable from there, without creating a release | Deleted automatically after 90 days by default |
| Firebase App Distribution | Testers get an email invitation and are notified of new builds | Needs a Firebase project with the app registered; one more external service |
| Google Play internal testing | Installation through the Play Store | US$25 one-time registration fee and identity verification |

**Decision: APK on GitHub Releases.** See [ADR 5002](../adr/tools/5002-android-kotlin-compose-mobile-app.md).
