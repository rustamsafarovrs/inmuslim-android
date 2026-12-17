# Testing `:uicomponents`

How to test, in general: [`docs/architecture.md#testing`](../docs/architecture.md#testing).

```bash
./gradlew :uicomponents:testDebugUnitTest
```

## JVM tests (`src/test`)

| Test            | Covers                                                                    |
|-----------------|---------------------------------------------------------------------------|
| `PrayerTest`    | `Timing.timeOf` reads each prayer's own field                             |
| `ErrorTextTest` | offline → "no connection" text, any other error → generic text           |

## Not tested

- The composables and shapes (`Button`, `ProgressIndicator`, `LargeTopAppBar`, `ErrorBottomSheet`,
  `StarBadge`, `PrayerIcon`, `MihrabShape`, `ReminderTimePicker`, `OptionRow`, `MessageState`,
  `CitySearchField`, `RegionList`): there are no Compose UI or
  screenshot tests.
- `notificationToggle`, which asks for `POST_NOTIFICATIONS` through the activity result API and
  shows a snackbar: it needs a device and a permission dialog.

There are no instrumented tests.
