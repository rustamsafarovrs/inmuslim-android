# Testing `:data`

How to test, in general: [`docs/architecture.md#testing`](../docs/architecture.md#testing).

```bash
./gradlew :data:testDebugUnitTest
```

## What is tested

JVM only (`src/test`).

| Package             | Test                   | Covers                                                                    |
|---------------------|------------------------|---------------------------------------------------------------------------|
| `data.api`          | `UserAgentInterceptorTest` | the app's `User-Agent` replaces any other                             |
| `data.preferences`  | `PreferencesTest`      | see below                                                                 |
| `data.repositories` | `MappersTest`          | DTO → model mapping; each prayer time stays in its own field; the fasting times are read from `ramadan_period`, null for a day outside Ramadan and when missing |
|                     | `ErrorHandlerTest`     | unreachable host / IO → `ConnectionTimeoutException`, HTTP → `ApiException`, `MessageDTO` → its `msg`, anything else → `UnknownException` |
|                     | `RegionRepositoryTest` | progress then result, mapping, rejected / offline responses, saved region |
|                     | `TimingRepositoryTest` | requests the given region's times, mapping, error mapping                  |

`UserRepository` stays in `:app` because it fetches the FCM token, and its test stays there too.

- **Known bug:** a response with `result != 0` loses the server's `msg`. `ErrorHandler` only reads
  it from a `MessageDTO`, which no response type is, so the error ends up as `UnknownException`.
  The repository tests only check that an `Error` comes back, so fixing this won't break them.

`PreferencesTest` checks that:

- a new install is empty: both ids are `-1`, the token and visit date are `""`, the visit day count
  is `0`, and every flag is `false` (haptics and the tasbih reminder included) except the Kahf
  reminder, which is on; the tasbih reminder time is 20:00
- reading the reminder defaults writes nothing, so the install still counts as empty
- `isEmpty` turns false after the first write, which `DefaultLocaleInitializer` relies on
- every value reads back as saved, and haptics can be turned back off

## Test fixtures

### `inMemoryPreferences()`

`Preferences` takes a `Context`, which can't be built on the JVM. `src/testFixtures` ships
`inMemoryPreferences()`, which returns a **real** `Preferences` over a map-backed
`SharedPreferences` (`InMemorySharedPreferences`). Any class that takes `Preferences` (the network
repositories, `TasbihRepositoryImpl`, the `:app` ViewModels) can then be tested in `src/test`.

```kotlin
testImplementation(testFixtures(project(":data")))

private val preferences = inMemoryPreferences().apply { saveRegionId(3) }
private val repository = RegionRepository(FakeApi(), preferences, ErrorHandler())
```

- Each call returns **new, empty storage**. Pass one instance to every repository that must see the
  same values.
- `Preferences` creates one `Editor` and keeps it for its whole life. So the fake's `Editor` writes
  its pending changes on every `apply()`/`commit()` and then clears them.
- JVM only. On a device, use `Preferences(context)`. It writes to the test APK's real `prefs`
  file, so set any value a test depends on first instead of assuming a default.

### `FakeApi`

`data.api.FakeApi` implements `Api` with one property per endpoint (`regions`, `timing`,
`registerUser`, `updateMessagingId`). Assign a `Result` before the call; an endpoint left
unassigned fails with "unused". It records `timingRequests` and `registerRequests`. To see a
loading state, call `holdResponses()` and every call stays suspended until `releaseResponses()`.

```kotlin
private val api = FakeApi().apply { regions = Result.failure(UnknownHostException()) }
```

## Not tested

- `DataModule` and `NetworkModule` are Hilt wiring.
- `SettingsRepository` passes straight through to `Preferences`; it's exercised by the
  settings and onboarding ViewModel tests.

There are no instrumented tests. `build.gradle.kts` turns them off (`androidTest.enable = false`):
otherwise the test fixture gives the module a test APK that crashes on a device with nothing to run.
