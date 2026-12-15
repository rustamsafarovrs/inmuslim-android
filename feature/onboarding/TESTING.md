# Testing `:feature:onboarding`

How to test, in general: [`docs/architecture.md#testing`](../../docs/architecture.md#testing).

```bash
./gradlew :feature:onboarding:testDebugUnitTest              # JVM, runs in CI
./gradlew :feature:onboarding:testDebugUnitTest --tests '*OnboardingViewModelTest'
```

## JVM tests (`src/test`)

| Test                      | Covers                                                                |
|---------------------------|-----------------------------------------------------------------------|
| `OnboardingViewModelTest` | regions load / loader / error and retry, search, the city step needs a region, leaving it loads that region's times once per region, back, toggles, the tasbih reminder (off at 20:00, time picker, nothing saved or scheduled before getting started), a denied permission reported per reminder, getting started saves region + haptics + Kahf reminder + tasbih reminder, schedules the reminder only when it's on and tags analytics, step and language events |

The module has no data layer of its own: the ViewModel takes the **concrete** repositories from
`:data`. The test builds real ones from the shared fixtures instead of faking them:

```kotlin
private val api = FakeApi()                                    // :data test fixture
private val preferences = inMemoryPreferences()                // :data test fixture
private val analytics = FakeAnalyticsTracker()                 // :analytics test fixture
private val scheduler = FakeTasbihReminderScheduler()          // :core test fixture

private fun viewModel() = OnboardingViewModel(
    analytics,
    RegionRepository(api, preferences, ErrorHandler()),
    TimingRepository(api, preferences, ErrorHandler()),
    SettingsRepository(preferences),
    scheduler,
)
```

- The ViewModel loads the regions in `init`, so assign `api.regions` **before** building it.
- Nothing is saved until `DidClickStart`. To check that an earlier step didn't write, read
  `preferences` (the region id stays `-1`) and `scheduler.scheduled` (stays empty).

## Not tested

- The composables (`OnboardingScreen`, the steps and their components): there are no Compose UI tests.
- Switching the language: the screen calls `setAppLanguage` itself (API 33+). The test only checks
  the `LanguageSelected` event.
- Asking for `POST_NOTIFICATIONS` when either reminder is turned on, and the "notifications
  blocked" snackbar: `notificationToggle` in `:uicomponents` does both. The test only sends the
  events it ends in (`DidToggle…Reminder` / `DidDeny…ReminderPermission`).

There are no instrumented tests.
