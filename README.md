# ForkDuel

ForkDuel is a GitHub-themed, 1v1 "logic duel" Android app: two developers are
matched against the same daily coding challenge, and the app shows how their
solutions compare (execution time, complexity, and a set of performance
attributes — Logic, Speed, Accuracy, Consistency, Reading), who won the duel,
and how the player's ranking changed.

The whole UI is built with **Jetpack Compose** (no XML layouts), in a
**single Activity** that navigates between screens with **Navigation 3**.
All data is mocked locally; there is no backend, database, login, or API key.

## Screens

- **Home** — the list of today's duels in a `LazyColumn`, with a search field
  that filters by challenge title or opponent. The list is loaded by a
  `suspend` function that simulates a network request (a delay followed by
  decoding a mocked JSON response with kotlinx.serialization). A `ViewModel`
  exposes a `StateFlow<HomeUiState>`, observed with
  `collectAsStateWithLifecycle`, covering four states:
  - **Loading** — progress indicator while the request runs;
  - **Error** — message plus a "Try again" button (the very first request is
    made to fail on purpose so this state can be seen and tested);
  - **Empty** — no duels, or no duels matching the search;
  - **Success** — the list of duels.
- **Duel result** — opened by tapping a duel. Code comparison of your
  solution vs. the opponent's (with syntax highlighting, execution time and
  complexity), attributes
  comparison, verdict (win/loss), and updated ranking.
- **Profile** — opened from the avatar in the Home header. The player's
  attributes, average, and current ranking.

### Navigation

Routes are `@Serializable` keys (`HomeRoute`, `DuelResultRoute`,
`ProfileRoute`) on a Navigation 3 back stack created with
`rememberNavBackStack`. Navigating forward adds a key to the back stack and
going back removes it (via the "← Back" button or the system Back gesture).
The chosen challenge is passed as a typed argument:
`DuelResultRoute(val challenge: ChallengeInfo)`.

### Data model

`ChallengeInfo` is an immutable `@Serializable data class`. Two fields are
nullable on purpose — `difficulty: String?` and `estimatedMinutes: Int?` —
because not every challenge has them. When one is `null`, the UI simply
doesn't show it (no placeholder or invented value).

## Prerequisites

- **Android Studio** — a recent stable version with support for Android
  Gradle Plugin 9.4 and Gradle 9.6.
- **Gradle 9.6.0** (downloaded automatically by the Gradle wrapper on the
  first sync; no manual install needed).
- **JDK 25** (the JetBrains Runtime bundled with Android Studio is used to
  build the project; no separate JDK install needed).
- **Android SDK platform 37.1** (`compileSdk`). Android Studio downloads it
  automatically during Gradle sync if it's missing.
- An emulator or physical device running **Android 8.0 (API 26)** or newer.
- Built and tested on Windows 11.

## Running locally

1. Clone the repository:
   ```
   git clone https://github.com/Alisondv/ForkDuel.git
   ```
2. Open the project folder in Android Studio and let Gradle sync finish.
   No API keys, secrets, or extra configuration are needed.
3. Select the `app` run configuration and an emulator/device, then click **Run**.

To build from the command line instead (Windows; on macOS/Linux use
`./gradlew`):

```
.\gradlew.bat assembleDebug        # builds app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest    # runs the JVM unit tests
```

If Gradle reports that `JAVA_HOME` is not set, point it at Android Studio's
bundled JDK first, e.g. in PowerShell:
`$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'`.

## Project structure

```
app/src/main/java/com/alison/forkduel/
├── MainActivity.kt              single Activity, hosts the Compose UI
├── ChallengeInfo.kt             @Serializable models (challenge, solution, attributes)
├── data/
│   ├── ChallengeRepository.kt   simulated network call + mocked JSON
│   └── PlayerProfile.kt         mocked player data
├── navigation/
│   └── ForkDuelNavigation.kt    routes + NavDisplay (Navigation 3)
└── ui/
    ├── theme/Theme.kt           Material 3 theme built from colors.xml
    ├── components/              shared cards, pills, header, avatar, back button
    ├── home/                    HomeScreen, HomeViewModel, HomeUiState
    ├── result/                  DuelResultScreen, code syntax highlighter
    └── profile/                 ProfileScreen
```

Colors, dimensions and strings stay in `res/values` (`colors.xml`,
`dimens.xml`, `strings.xml`) and are read from Compose with
`colorResource`, `dimensionResource` and `stringResource`.

## Libraries used

- **Jetpack Compose** (BOM `2026.12.00`: `ui`, `material3`, `ui-tooling`) —
  declarative UI toolkit used for every screen.
- **androidx.activity:activity-compose** — `ComponentActivity.setContent` and
  `enableEdgeToEdge`, to host Compose in the single Activity.
- **androidx.navigation3** (`navigation3-runtime`, `navigation3-ui` `1.2.2`) —
  back stack, `NavDisplay`, and typed, serializable routes.
- **androidx.lifecycle** (`lifecycle-viewmodel-compose`,
  `lifecycle-runtime-compose`, `lifecycle-viewmodel-navigation3` `2.11.1`) —
  `ViewModel` + `viewModelScope`, `collectAsStateWithLifecycle`, and
  ViewModels scoped to each Navigation 3 back stack entry.
- **kotlinx.serialization** (`kotlinx-serialization-json` `1.12.0`, Kotlin
  serialization plugin) — decodes the mocked JSON response and makes the
  navigation routes serializable.
- **Kotlin Compose compiler plugin** (Kotlin `2.4.10`) — required to compile
  `@Composable` functions.
- **androidx.core-ktx** — Kotlin extensions for core Android APIs.
- **com.google.android.material** — provides the `Theme.Material3` parent
  used by the window theme (`Theme.ForkDuel`).
