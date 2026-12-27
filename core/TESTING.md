# Testing `:core`

How to test, in general: [`docs/architecture.md#testing`](../docs/architecture.md#testing).

```bash
./gradlew :core:testDebugUnitTest
./gradlew :core:connectedDebugAndroidTest          # device or emulator required
```

## JVM tests (`src/test`)

| Test                  | Covers                                                                                    |
|-----------------------|-------------------------------------------------------------------------------------------|
| `DateUtilsTest`       | formatting a `Date`, a timestamp and an ISO string; `applyTimeZone` parsing as UTC; `null` for missing input; `formatDuration` |
| `NumberFormatterTest` | thousands grouping follows the default locale (`1,234,567` / `1.234.567`)                 |
| `TimeUtilsTest`       | parsing, 12/24-hour formatting, countdown, time of day, date and next date from a timestamp          |

`DateUtilsTest` and `NumberFormatterTest` depend on the JVM defaults, so they set them in
`@Before` and restore them in `@After`. `DateUtilsTest` uses `Locale.US` and `Asia/Dushanbe`
(UTC+5, no daylight saving). Do the same in any new test that formats dates or numbers. Otherwise
the result depends on the machine running it. `TimeUtilsTest` builds its timestamps with the
default `Calendar`, so it passes in any time zone.

## Instrumented tests (`src/androidTest`)

| Test              | Covers                                                                                    |
|-------------------|-------------------------------------------------------------------------------------------|
| `AppLanguageTest` | the language the app is shown in, read from a `Configuration`: skips device languages without strings, falls back to Tajik |

It needs a device only because `Configuration.setLocales` and `LocaleList` are Android classes.

## Test fixtures

### `MainDispatcherRule`

`src/testFixtures` ships a JUnit rule for ViewModel tests in other modules. It swaps
`Dispatchers.Main`, which `viewModelScope` uses, for an `UnconfinedTestDispatcher`, so a coroutine
launched by the ViewModel runs right away. It brings `junit` and `kotlinx-coroutines-test` with it
(`testFixturesApi`).

```kotlin
testImplementation(testFixtures(project(":core")))

@get:Rule
val mainDispatcherRule = MainDispatcherRule()
```

### `FakeTasbihReminderScheduler`

Stands in for `TasbihReminderScheduler`, which WorkManager implements in `:feature:tasbih`. It
records each `schedule` call's minute of the day in `scheduled` and counts `cancel` calls in
`cancelCount`; `scheduleIfMissing` fails with "unused". `:app` (notifications screen) and
`:feature:onboarding` use it.

The module applies the Compose compiler plugin, which also runs on the test fixtures. That is why
`build.gradle.kts` puts the Compose runtime (`compose.ui`) on their classpath.

## Not tested

- **Unparseable input to `DateUtils`.** The `catch` branch calls `android.util.Log.e`, which throws
  "Method … not mocked" on the JVM. That branch can only be tested on a device, or after enabling
  `unitTests.isReturnDefaultValues`.
- `Router`, a thin wrapper over Navigation 3's back stack. `TextRes` resolution needs a `Context`. `theme/` is
  Compose UI.
- `Resource`, `BaseState`, `TitleValue` and `Screen` are plain data with no logic.
- `setAppLanguage`, which changes the per-app language through `LocaleManager` (API 33+),
  `is24HourFormat`, `rememberIs24HourFormat` and `areNotificationsEnabled`, which read system settings, and
  `openNotificationSettings`, which starts a system screen.
