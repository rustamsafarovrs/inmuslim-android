# Testing `:app`

How to test, in general: [`docs/architecture.md#testing`](../docs/architecture.md#testing).

```bash
./gradlew :app:testDebugUnitTest                  # JVM, runs in CI
./gradlew :app:testDebugUnitTest --tests '*HomeViewModelTest'
./gradlew :app:connectedDebugAndroidTest          # device or emulator required
```

## JVM tests (`src/test`)

| Package             | Test                    | Covers                                                                    |
|---------------------|-------------------------|---------------------------------------------------------------------------|
| `data.repositories` | `UserRepositoryTest`    | registration saves the user id only on success; `needRegister()` in debug; review flag; review asked from the third day of use, never again once requested |
| `ui.home`           | `HomeViewModelTest`     | the saved region's times + hero + statuses, first-load loader, translated error sheet and dismiss, refresh, reload a minute after midnight / on a later day / after a failed load but not when the prayer changes, the new region's times behind a loader after a region change, the fast only during Ramadan, the fast frozen at midnight until the new day's times load and hidden when they don't, hidden when the screen comes back on a later day, a slow older load not replacing the new day's or region's times, review from the third day |
|                     | `PrayerScheduleTest`    | which prayer is current or next at a given second, countdown, progress, statuses; the fast: before it starts / the sun's progress / over from iftar, equal within a minute, the eve and the last day of Ramadan |
| `ui.launch`         | `LaunchViewModelTest`   | onboarding vs main, `AppLaunched`, user id and region identity (`null`, never `"-1"`) |
| `ui.region`         | `RegionViewModelTest`   | loading, error kept until a retry succeeds, the saved region starts selected, search by name, save allowed only for another region, saving stores it and tags analytics |
| `ui.notifications`  | `NotificationsViewModelTest` | shows the saved reminders; the Kahf toggle saves and reports; the tasbih reminder is off at 20:00 by default, turning it on / off saves and schedules / cancels, a picked time is saved and rescheduled only while it's on, dismissing the picker keeps the time, blocked notifications (per reminder) and opening the system settings are reported |
| `ui.settings`       | `SettingsViewModelTest` | each click is reported (region, language, notifications); the haptic toggle shows the saved value, saves and reports |
| `ui`                | `AnalyticsMappersTest`  | each `Screen` maps to its own `AnalyticsScreen`, and every `AnalyticsScreen` is reachable |

The network repositories other than `UserRepository`, `TimeUtils`, `Prayer`, `toErrorText` and the
onboarding ViewModel moved out of `:app` with their tests: see [`data`](../data/TESTING.md),
[`core`](../core/TESTING.md), [`uicomponents`](../uicomponents/TESTING.md) and
[`feature/onboarding`](../feature/onboarding/TESTING.md).

### Writing a ViewModel test

The ViewModels here take **concrete** repositories. Build real ones from fakes, so the repository
and its error mapping are tested along with the ViewModel:

```kotlin
@get:Rule
val mainDispatcherRule = MainDispatcherRule()                  // :core test fixture

private val api = FakeApi()                                    // :data test fixture
private val preferences = inMemoryPreferences()                // :data test fixture
private val analytics = FakeAnalyticsTracker()                 // :analytics test fixture

private fun viewModel() = RegionViewModel(analytics, RegionRepository(api, preferences, ErrorHandler()))
```

`FakeApi` is a `:data` test fixture, described in [`data/TESTING.md`](../data/TESTING.md).

`NotificationsViewModel` also takes a `TasbihReminderScheduler`: pass `FakeTasbihReminderScheduler`, a
`:core` test fixture described in [`core/TESTING.md`](../core/TESTING.md).

A `*VMEvent` sent through a `Channel` is read with `runTest { viewModel().event.first() }`.

### Things to know

- **`HomeViewModelTest` starts from a registered install with a push token.** A fresh install
  would make `HomeViewModel` call `UserRepository.updateMessagingId()` → `FirebaseMessaging`, or
  register with `Utils.getDeviceInfo()` → `Build.*`, and neither works on the JVM.
- **Unit tests only exist for debug**, where `BuildVars.BUILD_TYPE` is `TEST` and `needRegister()`
  is always `false`. The release branch can't be reached.
- **`HomeViewModel` reads the time from an injected `WallClock`.** `HomeViewModelTest` passes
  `{ now }` and sets `now`. `DidStart` starts a loop that ticks once a second; it stays suspended
  until a test calls `tickTo(millis)`, which sets the clock and advances the test dispatcher by one
  second. Which prayer is current at which second is still `PrayerScheduleTest`'s job.

## Instrumented tests (`src/androidTest`)

| Test                           | Covers                                                                         |
|--------------------------------|--------------------------------------------------------------------------------|
| `DefaultLocaleInitializerTest` | new install → `tg-TJ`; keeps a language restored from a backup; keeps an updated install's language; keeps a language chosen later. API 33+ only |

- `DefaultLocaleInitializerTest` clears the `prefs` file and the per-app language before and after
  each test, because `App.onCreate` has already run the initializer by the time a test starts.
- `connectedDebugAndroidTest` installs the debug app (`tj.rsdevteam.inmuslim.beta`) and
  **uninstalls it afterwards**, along with its data on that device.

## Not tested

- Composables (home, region, settings, notifications screens and their components): there are no Compose UI tests.
  That includes the system notification settings row, which reads `areNotificationsEnabled` on every resume.
- `MainActivity`, `LaunchActivity`, `MessagingService` and `InAppUpdateManager`, which wrap
  Android, Firebase or Play APIs. That includes dropping a `kahf`-tagged push when the reminder is off.
- `UserRepository.updateMessagingId()`, until fetching the Firebase token sits behind an interface.
- Asking for `POST_NOTIFICATIONS` and the "notifications blocked" snackbar when turning either
  reminder on, `App` re-enqueuing the reminder, and `MainActivity` opening the tasbih list from it.
- The once-a-second tick in `HomeViewModel` (`DidStart` / `DidStop`).
