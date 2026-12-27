# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**inmuslim-android** — Android app showing Islamic prayer times for a selected region, plus a tasbih (dhikr counter) feature with history. Push notifications via FCM, in-app review and in-app update.

- **App ID**: `tj.rsdevteam.inmuslim` (debug builds get `.beta` suffix and app name "Inmuslim Beta")
- **Version**: 1.10.0 (code 15) — `appVersionName` + `appVersionCode` in `gradle/libs.versions.toml`; `:core` exposes them as `BuildVars.VERSION_NAME` / `VERSION_CODE`
- **Min SDK 24 / compile SDK 37.1 / target SDK 37 / Java 21**: the Compose BOM needs API 37.1 to compile against; every module sets it with `compileSdk { version = release(…) { minorApiLevel = … } }` from `androidSdk` + `androidSdkMinor` in the version catalog
- **API base URL**: `https://inmuslim.rsdev.pro/api/` — a `buildConfigField` in `core/build.gradle.kts`, read via `BuildVars.BASE_URL`

---

## Build, Test, Lint

```bash
./gradlew assembleDebug                      # debug APK
./gradlew installDebug
./gradlew test                               # all unit tests, all modules
./gradlew :feature:tasbih:testDebugUnitTest  # one module's unit tests
./gradlew :feature:tasbih:testDebugUnitTest --tests '*TasbihDatesTest'         # one class
./gradlew :feature:tasbih:testDebugUnitTest --tests '*GetTasbihUseCaseTest.<method>'  # one test
./gradlew connectedDebugAndroidTest           # instrumented tests (Room-backed DAO, repository, VMs) — needs a device
./gradlew detekt                             # all modules
./gradlew :app:detekt --auto-correct         # formatting rules are auto-fixable
./gradlew lint                               # warningsAsErrors = true
./gradlew installGitHooks                    # pre-commit hook: detekt + lint
```

Tests use JUnit 4 + `kotlinx-coroutines-test` with fakes, never mocks. Shared fakes are Gradle test fixtures of the module that owns the type: `FakeAnalyticsTracker` (`:analytics`), `inMemoryPreferences()` and `FakeApi` (`:data`), `MainDispatcherRule` (`:core`). Where each layer is tested and how: [`docs/architecture.md#testing`](docs/architecture.md#testing). Each module with tests has a `TESTING.md` covering what it tests and the module's gotchas; update it when you add or move tests.

The pre-commit hook (`scripts/git-hooks/pre-commit.sh`) runs `detekt` **and** `lint` and blocks the commit on failure — run both locally before committing. CI (`.github/workflows/static-analysis.yml`) runs `./gradlew detekt` and `./gradlew lint` as two parallel jobs on every branch push; `.github/workflows/test-action.yml` runs the unit tests. Both reuse Gradle's build cache between runs, which only `develop` and `master` save. On a push to `master`, `.github/workflows/tag-release.yml` tags the commit with `appVersionName` from `gradle/libs.versions.toml`, unless that tag already exists.

**Signing**: put these in `local.properties`; keystores live in `config/`.

```
DEBUG_STORE_PASSWORD=...   DEBUG_KEY_ALIAS=...   DEBUG_KEY_PASSWORD=...
RELEASE_STORE_PASSWORD=... RELEASE_KEY_ALIAS=... RELEASE_KEY_PASSWORD=...
```

Debug builds are *not* release-shrunk; release enables minify + resource shrinking.

---

## Modules

```
:app             application — activities, navigation graph, home/region/settings/notifications screens,
                 UserRepository, FCM service, AppModule
:core            Router/Screen, Resource, BaseState, TextRes, TitleValue, theme,
                 DateUtils/TimeUtils/NumberFormatter, AppLanguage, BuildVars (owns BASE_URL BuildConfig field),
                 the `TasbihReminderScheduler` interface, notification checks (`areNotificationsEnabled`,
                 `openNotificationSettings`)
:data            `Preferences`, Retrofit `Api` + DTOs, models, mappers, `ErrorHandler`,
                 Region/Timing/Settings repositories; DataModule + NetworkModule
:analytics       AnalyticsTracker/AnalyticsEvent/AnalyticsScreen + FirebaseAnalyticsTracker;
                 `explicitApi()` is on, so every public declaration needs an explicit modifier
:res             ALL string/drawable/font resources — R class is `tj.rsdevteam.inmuslim.res.R`
:uicomponents    shared Compose widgets (namespace `tj.rsdev.uicomponents`): Button,
                 ProgressIndicator, LargeTopAppBar, ErrorBottomSheet(+Config), and what home and
                 onboarding share: Prayer/PrayerIcon/timeOf, StarBadge, highlightColors,
                 segmentShape, MihrabShape/mihrabPath/girihPath, toErrorText, the reminder switches'
                 notificationToggle (permission request + "blocked" snackbar) and ReminderTimePicker, and the
                 city picker onboarding and the region screen share: CitySearchField, RegionList, OptionRow, MessageState
:feature:fasting  Home's Ramadan card, no screen or ViewModel: `FastingCard`, `Fasting` and
                 `FastingSchedule`, which works out the fast at a given second
:feature:onboarding  first-run flow, one screen; no data layer of its own, uses `:data`'s repositories
:feature:tasbih  self-contained feature: Room DB, repository, use cases, 4 screens
```

Dependency direction: `app` → everything; `feature:onboarding` and `feature:tasbih` → `analytics`, `core`, `data`, `res`, `uicomponents`; `feature:fasting` → the same without `analytics`; `uicomponents` → `core`, `data`, `res`; `data` → `core`; `core` → `res`; `analytics` → nothing in the project.

**Gotcha:** `UserRepository` is the one network repository still in `:app` (it fetches the FCM token), in the same `tj.rsdevteam.inmuslim.data.repositories` package as the ones in `:data`. Everything else network-related, `Api` and the Retrofit/Moshi/OkHttp setup included, lives in `:data`.

`build.gradle.kts` (root) applies detekt and the Compose stability analyzer to every Kotlin module automatically in an `afterEvaluate` block, and configures shared lint baseline/`warningsAsErrors`. New modules inherit this — don't re-declare the detekt plugin per module.

---

## Architecture

MVVM + unidirectional data flow, Compose UI throughout. The full guide with examples — each layer, UIEvent/VMEvent, and how to test use cases and repositories — is [`docs/architecture.md`](docs/architecture.md).

```
Composable  →  *UIEvent  →  ViewModel  →  UseCase (tasbih) / Repository  →  Api | Room | Preferences
     ↑                          │
  *ScreenState  ←───────────────┘   (VM → UI one-shot signals: *VMEvent Flow, e.g. LaunchVMEvent)
```

### State & events

- Each screen has an immutable `*ScreenState` data class; the ViewModel holds it in a `private val _state = MutableStateFlow(...)` and exposes `val state = _state.asStateFlow()`. Change it only with `_state.update { it.copy(...) }`, read it inside the ViewModel with `state.value`, and collect it in the public composable with `val state by viewModel.state.collectAsStateWithLifecycle()`.
- Newer screens embed `BaseState` (`isLoading`, `error`, `isFormValid`, `isOffline`) as a `base` field and update it with `_state.update { it.copy(base = it.base.copy(...)) }`.
- UI → VM goes through a `*UIEvent` sealed class handled by a single `fun handleEvent(event: ...)`. VM → UI one-shot signals use a `*VMEvent` Flow (see `LaunchViewModel`/`LaunchActivity`).
- Async results are wrapped in `Resource<T>` (`InProgress` / `Success` / `Error`). Repositories return `Flow<Resource<T>>` built with `flow { emit(Resource.InProgress()); ... }`.

### Screen composable pattern

Every screen is a **pair** of composables — a public one (no args, or only its route's arguments, e.g. `TasbihScreen(tasbihId)`) that wires up DI/navigation, and a private stateless one with default-valued lambdas so `@Preview` works:

```kotlin
@Composable
fun TasbihListScreen() {
    val router = LocalRouter.current
    val viewModel: TasbihListViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    TasbihListScreen(
        state = state,
        didClickBack = { router.navigateUp() },
        didSelectTasbih = { router.navigate(Screen.TasbihCalculator(it.id)) },
    ) { viewModel.handleEvent(it) }
}

@Composable
private fun TasbihListScreen(
    state: TasbihListScreenState,
    didClickBack: () -> Unit = {},
    eventHandler: (TasbihListUIEvent) -> Unit = {},
) { ... }
```

Navigation callbacks are named `didClickX` / `didSelectX`; UI events are named `DidClickX` / `DidDismissX`.

### Edge-to-edge

Both activities call `enableEdgeToEdge()`; `MainActivity` picks the status bar icons itself, because below Android 12 the app stays light in the system's dark theme. `MainActivity` is `adjustResize`, so the keyboard arrives as an inset. App bars, `Scaffold` and `ModalBottomSheet` already handle the system bars and the display cutout, so don't pass them insets. The `Scaffold`'s content padding is always named `safeArea`. A scrolling screen puts it inside the scroll (`contentPadding` of a lazy list, `.verticalScroll(...).padding(safeArea)` for a `Column`), never around it, so the content passes behind the navigation bar. With sticky headers the top padding stays outside the list, or they stick under the app bar (`TasbihHistoryScreen`). Whatever has no `Scaffold` padding of its own (a `bottomBar`, a full-screen background, the update snackbar) uses `WindowInsets.safeSidesAndBottom` (`:uicomponents`).

### Navigation

Navigation 3. Routes are `@Serializable` data objects/data classes in `core/router/Screen.kt`, a sealed class implementing `NavKey`; they must stay `data` so their `toString()` (Nav3's default content key, which keys saved state and ViewModels) is stable across process death. The back stack is `rememberNavBackStack(startDestination)` in `MainActivity`, shown by a `NavDisplay` in `MainActivity.Navigation()` whose `entryProvider` uses `screen<Screen.X>` (`ui/NavTransitions.kt`), not `entry<>`: it wraps the destination in `OpaqueScreen`, so no screen shows the one beneath it. `rememberViewModelStoreNavEntryDecorator()` scopes each screen's ViewModels to its entry. The NavDisplay's transitions copy One UI 9's activity transitions (`samsung_activity_*` in Samsung's `framework-res`): the new screen slides in full-width over the old one, which shifts 120dp and dims 18% in the first 150ms; open is 450ms and close is 400ms, each with its own curve (`AppConst`). The dim is the screen fading over the NavDisplay's black background. Swipe-back plays the same close transition through `predictivePopTransitionSpec`. Navigation goes through `Router` (`navigate`, `navigateUp`, `navigateAsRoot`, `canNavigateUp`, `currentScreen`), obtained from `LocalRouter.current` — never pass the back stack itself around. `navigate` ignores a route that is already on top, because the same key twice on the stack would share saved state and a ViewModel store. Route arguments reach a screen through its `screen<>` lambda (`screen<Screen.TasbihCalculator> { TasbihScreen(it.tasbihId) }`), and its ViewModel through Hilt assisted injection: `@HiltViewModel(assistedFactory = …)`, `@Assisted` constructor parameter, `hiltViewModel<VM, VM.Factory> { it.create(id) }`. Adding a screen means: new `Screen` entry + `screen<>` registration in `MainActivity`.

`LaunchActivity` is the launcher; it decides via `LaunchViewModel` whether onboarding is needed (no region saved yet) and starts `MainActivity` with the `Const.OPEN_ONBOARDING` extra, which selects `Screen.Onboarding` vs `Screen.Main` as start destination.

### Onboarding

`:feature:onboarding` is one route with four steps held in `OnboardingViewModel` (`OnboardingStep`: welcome + language → city → quick setup → ready). Nothing is saved until "Get started": region, haptics, the Kahf reminder and the tasbih reminder (on/off and time, scheduled only then) are written together, so an onboarding left halfway starts over on the next launch. The language list only shows on API 33+; picking one calls `Context.setAppLanguage` (`LocaleManager`), which recreates `MainActivity` while the ViewModel keeps the step. The selected language is read back from `LocalConfiguration` via `AppLanguage.of`, not stored. Leaving the city step prefetches that region's times for the ready step (`TimingRepository.getTiming(regionId)`). `Screen.Regions` is now only opened from Settings; saving there goes back to Home with `navigateAsRoot(Screen.Main)`, which keeps Home's ViewModel, so `HomeViewModel` reloads the times on `DidStart` when the saved region changed.

### DI

Hilt everywhere. `@HiltViewModel` ViewModels, `hiltViewModel()` (from `androidx.hilt.lifecycle.viewmodel.compose`) in composables, `@AndroidEntryPoint` activities, `@HiltAndroidApp` on `App`. Modules are per-concern and per-module: `app/di/modules/AppModule` (`WallClock`), `data/di/NetworkModule` (Moshi, OkHttp, Retrofit, `Api`, `ErrorHandler`), `data/di/DataModule` (`Preferences`), `feature/tasbih/di/DatabaseModule` (Room), `RepositoryModule` (`@Binds` interface → impl) and `ReminderModule` (binds `:core`'s `TasbihReminderScheduler` to WorkManager, so onboarding can schedule without depending on `:feature:tasbih`). Workers are `@HiltWorker`s: `App` is the WorkManager `Configuration.Provider` (with `HiltWorkerFactory`), so the manifest removes WorkManager's default `androidx.startup` initializer.

### Networking

Retrofit + Moshi with `ResultCallAdapterFactory`, so `Api` methods return `Result<DTO>`. Repositories check `result.isSuccess && result.getOrNull()?.result == 0`, map the DTO via an extension in `Mappers.kt`, and otherwise delegate to `ErrorHandler.getError(result)`, which converts to `ApiException` / `ConnectionTimeoutException` / `UnknownException`. Logging interceptor is BODY only when `BuildVars.BUILD_TYPE == BuildType.BETA`. `UserAgentInterceptor` sends `User-Agent: Inmuslim/<version name> (Android <release>; <BETA|PROD>)` with every request.

```
GET  /region/get-regions
GET  /timing/get-timing?regionId={id}
POST /user/register-user
POST /messaging/update-messaging-id
```

`get-timing` also returns `ramadan_period` (`Timing.ramadan`): the fast's start and end for `today` and `tomorrow`, each null on a day outside Ramadan, and the whole object null when both are. While it's there, Home shows `FastingCard` (`:feature:fasting`) between the hero and the schedule, from `FastingSchedule.fastingAt`: only `tomorrow` means the eve of Ramadan (greeting instead of the sun line), only `today` its last day (tomorrow is Eid: a gold row that turns into the Eid greeting at iftar). From iftar (`FastingPhase.OVER`) the finished day takes the place of the sun line and tomorrow is the larger row. `Fasting` changes once a minute, not on the clock's every tick, so the card skips recomposition in between. If midnight passes with Home open, it stays as it was until the new day's times load, and disappears if they don't. They load at 00:01 (`MIDNIGHT_RELOAD_DELAY_MILLIS`), because at 00:00 on a phone running ahead the server still answers with yesterday's; anything loaded in that first minute is loaded again after it. The reason to wait for them: yesterday's times on today's clock could announce a fast on Eid. Coming back to Home on a later day hides it until they load. The sun line is Material's `LinearWavyProgressIndicator` with the sun's place clipped out of it. Its ornament, glow and wave animate in the draw phase only: `FastingOrnament` rasterizes the girih into an alpha mask once per size and draws it through moving shaders, so don't read an animated value during composition or in the `drawWithCache` build block there. With system animations off everything stands still.

`UserRepository.needRegister()` returns false in BETA builds — device registration is deliberately disabled for debug.

**Push filtering:** the Friday Surah Al-Kahf reminder arrives as a notification message with the FCM notification `tag` `"kahf"`. `MessagingService` overrides `handleIntent` (not just `onMessageReceived`) and drops it when `Preferences.isKahfReminderEnabled` is off — a background notification message is displayed by the SDK from inside `handleIntent` and never reaches `onMessageReceived`.

### Analytics

`AnalyticsTracker` (`:analytics`) is the only way anything is reported, and `AnalyticsEvent` is a
sealed catalogue of every event — adding a case there is how you add an event, so the taxonomy stays
in one reviewable file. Inject `AnalyticsTracker` into the ViewModel and log from `handleEvent` or
`init`; screen views are *not* logged per screen, `MainActivity.TrackScreenViews` reports them
centrally off the nav back stack, so a new screen needs a new `AnalyticsScreen` entry and a branch in
`Screen.toAnalyticsScreen()` (an exhaustive `when`, so a missing branch doesn't compile). `FirebaseAnalyticsTracker` is the only class touching the
Firebase SDK. Event names must be snake_case, ≤ 40 chars and never prefixed `firebase_`/`google_`/`ga_`.

Identity is separate from events: `setUserId` and `setUserProperty(AnalyticsProperty.REGION_ID, …)`
are re-applied by `LaunchViewModel.identify()` on every cold start, and pushed again the moment they
change (`HomeViewModel` after a successful registration, `RegionViewModel` on a confirmed region).

### Tasbih feature

Adds a layer the rest of the app doesn't have: `domain/usecases/*UseCase` classes with `operator fun invoke(...)`, sitting between ViewModels and `TasbihRepository` (interface + `TasbihRepositoryImpl`). Persistence is Room (`tasbih_db`, version 1, `exportSchema = false`), seeded with five default dhikr strings in a `RoomDatabase.Callback.onCreate`. Bumping the schema requires a version bump + migration there. Dates are stored as ISO `yyyy-MM-dd` strings; `TasbihDates.kt` resolves today/yesterday into a `RelativeDay`.

**Daily reminder** (`feature/tasbih/reminder`): turned on and timed in Settings → Notifications (`Screen.Notifications`, which also holds the Kahf reminder and a link to the system's notification settings for the app) or in onboarding's quick setup, stored in `Preferences` as `tasbih_reminder_enabled` + `tasbih_reminder_minutes` (minute of the day). It's a chain of one-time WorkManager jobs under one unique name, not a periodic job, so it doesn't drift from the chosen time: `TasbihReminderWorker` posts the notification, then enqueues the next day with `REPLACE`, which also cancels the run that's enqueuing it, so it has to be the worker's last step. `App.onCreate` re-enqueues with `KEEP` in case the chain was lost. Turning it on, like turning the Kahf reminder on, asks for `POST_NOTIFICATIONS` on API 33+ through `notificationToggle` (`:uicomponents`), called from the composable, not the ViewModel; a denial shows a snackbar that opens the app's notification settings. Turning a reminder off never asks. The notification opens `LaunchActivity` with `Const.FROM_TASBIH_REMINDER`, which forwards the extra so `MainActivity` pushes `Screen.TasbihList` over Home once, on a fresh start only.

---

## Conventions

**Formatting belongs in the UI layer.** ViewModels and domain models keep raw data (`"04:00:10"` strings, minutes as `Int`, ISO dates). The composable that calls `TimeUtils.formatTime` / `TimeUtils.formatMinutes` reads the time format itself, on Home with `rememberIs24HourFormat()` (`:core`), which reads it again on resume; never pass `is24Hour` from one composable to another; counts go through `NumberFormatter.format`. Never pre-format in a ViewModel or store a formatted copy of a domain model in state.

**Constants** are never declared at file level or in a companion object of the class that uses them. Each module has one const object at its root package: `Const` in `:core` (shared across modules: intent extras, `LOGCAT`, `MILLIS_IN_SECOND`, `MINUTES_IN_HOUR`), `Const` in `:data` (`tj.rsdevteam.inmuslim.data.Const`: prefs keys, `UNSET_ID`, network timeouts, `DEFAULT_TASBIH_REMINDER_MINUTES`), `AppConst`, `UiConst`, `FastingConst`, `OnboardingConst`, `TasbihConst`, `AnalyticsConst`. A value more than one module needs goes in `:core`'s `Const`, or in the lowest module that owns it; otherwise in the module's own object, `internal` unless another module reads it. Call sites import members (`import tj.rsdevteam.inmuslim.data.Const.UNSET_ID`), so the two `Const` objects never clash. An `object` or utils class (`DateUtils`, `TimeUtils`, `PrayerSchedule`, `FastingSchedule`) may keep its own `val`/`const val` inside it. Theme tokens (`Type.kt`, `Shape.kt`, `Theme.kt`), `LocalRouter`, `BuildVars` and the `AnalyticsParam`/`AnalyticsProperty` catalogues stay where they are.

**Strings** all live in `:res` (`values/` is Tajik — the default — plus `values-en/` and `values-ru/`), named `<scope>_<kind>_<name>`: `base_*`, `common_*`, `tasbih_*` with kinds `title`, `action`, `description`, `prayer`, `other`. Add a new string to all three files. Don't create `values-tg/` by hand: the `generate<Variant>TajikStrings` task in `res/build.gradle.kts` generates it at build time from the translatable strings of `values/`. Android 13+ adds the device languages after the chosen app language and uses the first one that has its own folder, so without `values-tg/` choosing Tajik on an English or Russian phone falls through to `values-en`/`values-ru`. For the same reason `app/build.gradle.kts` turns off App Bundle language splits (`bundle.language.enableSplit = false`): with splits on, Play installs only the device's languages, so `values-tg/` would never reach an English or Russian phone. For text that must travel through non-Composable layers, use the `TextRes` sealed class (`Raw` / `Res` / `ResParams`) and resolve it with `TextRes.resolve()` or `Context.getTextRes(...)`.

**Detekt** (`config/detekt/detekt.yml`, baseline `config/detekt/baseline.xml`): 120-char lines, 4-space indent, `CyclomaticComplexMethod` 15, `LongMethod` 60, `ReturnCount` 2, `LongParameterList` 6 (7 for constructors), `TooManyFunctions` 11, `MagicNumber` active, `ComplexCondition` 4. `FIXME:` and `STOPSHIP:` comments are forbidden. Prefer a scoped `@Suppress` with a clear reason over editing the baseline.

**Git**: base feature branches on `develop` and PR into `develop` — PRs to `master` are rejected. Branches are `feat/...` or `fix/...`. Update `CHANGELOG.md` under the current version heading for user-visible changes.

**What's new (Google Play)**: write it from the version's `CHANGELOG.md` section, as one code block with an `<en-US>` and a `<ru-RU>` tag. Each tag holds the same list in all three languages: Tajik first, then the tag's own language, then the third, with a blank line between languages and no headings:

```
<en-US>
• Tajik lines

• English lines

• Russian lines
</en-US>
<ru-RU>
• Tajik lines

• Russian lines

• English lines
</ru-RU>
```

Keep it to a few short lines per language, saying what the user notices ("The app now uses your whole screen", not "Edge-to-edge screens"), with related fixes merged into one line. Take terms from the `:res` strings (`Даҳонбандӣ`, `Ифтор`, `минтақа`). Google Play allows 500 characters per tag, all three languages included, so count them.

---

## Local Persistence

`Preferences` (`:data`) wraps a single `prefs` SharedPreferences file: `region_id`, `user_id`, `firebase_token`, `review_shown`, `haptic_enabled`, `kahf_reminder_enabled` (defaults to `true`), `tasbih_reminder_enabled` (defaults to `false`), `tasbih_reminder_minutes` (defaults to 20:00), `default_locale_applied`, `visit_date`, `visit_days`. `SettingsRepository` (`:data`) is the way to the toggles and the reminder time. `Const.UNSET_ID` (`:data`, `-1L`) is the "unset" sentinel for the two IDs. `visit_date`/`visit_days` count the distinct days Home was opened; `UserRepository.shouldRequestReview()` asks for an in-app review from the third one.

`App.onCreate` runs `DefaultLocaleInitializer` once per install: on Android 13+, while `prefs` is still empty (a new install; an update from an older version already has data there and keeps its language) it sets the per-app language to `tg-TJ` via `LocaleManager` (the exact tag the system picker stores; it can't match a bare `tg`), unless Android restored a per-app language. Install timestamps aren't used: Play can update an app before its first launch. "Clear storage" counts as a new install, since Android wipes the per-app language along with the data. `default_locale_applied` is saved only once the language is set; a failure is swallowed and retried on the next launch while `prefs` is still empty. `LaunchActivity` declares `configChanges="locale|layoutDirection"` so the language change never restarts it. Below API 33 it does nothing, because "Change language" there opens the device-wide settings and the user couldn't switch back.
