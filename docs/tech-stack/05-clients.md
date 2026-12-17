# Clients

| **#** | **Category** | **Required by** | **Tool** |
| --- | --- | --- | --- |
| **30** | Web app technology | A, S | Thymeleaf + htmx |
| **31** | Mobile platform | A, S | Android only |
| **32** | Mobile app technology | S | Kotlin + Jetpack Compose |
| **33** | Mobile app distribution | S | APK on GitHub Releases |

## 30. Web app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Thymeleaf + htmx** | **Stays in Java and Spring, and Spring Boot configures Thymeleaf automatically. No separate frontend build process is needed.** | **The web app is a second Spring Boot application to run, and each page needs a call to the backend.** |
| Thymeleaf + htmx inside the backend | One application and one Docker image; the login needs no extra step. | The shared requirements list the backend and the web application as separate components (p. 2). The two could not be released or scaled separately. |
| React + TypeScript | A single-page app in the browser that uses the same REST API as the mobile app. | In our proposed setup, it requires a separate npm build, frontend unit tests and coverage reporting, and additional CSRF configuration. The team has no previous experience with React. |
| Angular or Vue | Both can use the same REST API as the mobile app. | Typical setups introduce a separate frontend build process. |
| Next.js (React framework) | One of the frameworks React recommends for new apps. | Built for full-stack web applications. Our backend is already the Spring application, so we do not need its additional server-side features. |
| Vaadin Flow | The whole interface can be written in Java. | Depends on Vaadin-specific UI components. Its own browser testing tool, TestBench, requires a commercial licence. |

**Decision: Thymeleaf + htmx.** See [TDR 0003](../decisions/tdr/0003-thymeleaf-htmx-web-app.md).

## 31. Mobile platform

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Android only** | **Named as the example in the shared requirements (p. 1); its development tools install on Windows, macOS or Linux** | **iPhone users are not served (not required)** |
| iOS, alone or together with Android | Reaches iPhone users | Xcode needs macOS; with both, two apps to build |

**Decision: Android only.** See [TDR 0004](../decisions/tdr/0004-android-kotlin-compose-mobile-app.md).

## 32. Mobile app technology

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **Kotlin + Jetpack Compose** | **Android's recommended modern toolkit for building native UI** | **The team has to adapt to Kotlin and Compose** |
| Flutter | Apps for several platforms from a single codebase | Requires Dart in addition to Java |
| React Native | Builds native Android apps using React | Introduces Node.js as an additional development dependency |

**Decision: Kotlin + Jetpack Compose.** See [TDR 0004](../decisions/tdr/0004-android-kotlin-compose-mobile-app.md).

## 33. Mobile app distribution

| Option | Advantages | Disadvantages |
| --- | --- | --- |
| **APK attached to a GitHub Release** | **Releases are based on Git tags and can hold binary files, so each app version belongs to a release** | **Before installing, the phone must be set to allow apps from outside the Play Store** |
| APK as a workflow artifact only | Stored with each pipeline run and downloadable from there, without creating a release | Deleted automatically after 90 days by default |
| Firebase App Distribution | Testers get an email invitation and are notified of new builds | Needs a Firebase project with the app registered; one more external service |
| Google Play internal testing | Installation through the Play Store | US$25 one-time registration fee and identity verification |

**Decision: APK on GitHub Releases.** See [TDR 0004](../decisions/tdr/0004-android-kotlin-compose-mobile-app.md).
