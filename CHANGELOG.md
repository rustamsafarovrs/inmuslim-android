# Inmuslim Changelog

## 1.9.0

* New Features:
  * Fasting times for today and tomorrow on the home screen during Ramadan.
* Bug Fixes:
  * Fix the previous region's times showing after a region change on a slow connection.

## 1.8.0

* Updates:
  * Show build number in Settings.
* Health:
  * Send app version in the User-Agent header.

## 1.7.0

* Health:
  * Move API to the new domain.
  * New workflow to tag releases.
  * Faster CI with Gradle build cache.

## 1.6.0

* New Features:
  * Onboarding.
  * Notifications screen in Settings.
  * Daily tasbih reminder.
  * Tasbih haptics toggle.
* Updates:
  * Ask notification permission when enabling reminders.
  * New screen transitions.
  * Correct font weights for all text.
  * Redesigned region screen.
* Bug Fixes:
  * Fix a double tap opening the same screen twice.
* Health:
  * Update AGP and dependencies.
  * Migrate to Navigation 3.
  * New data and onboarding modules.
  * New analytics events.

## 1.5.0

* Updates:
  * Redesigned home screen.
  * Tajik as default language for new installs.
* Bug Fixes:
  * Fix Tajik language on English and Russian devices.
  * Fix error messages language.
  * Fix prayer times not updating at midnight.
  * Fix rating prompt showing too early.
* Health:
  * Update AGP and dependencies.
  * Unit and instrumented tests.
  * Architecture guide.

## 1.4.0

* New Features:
  * Tasbih history.
  * In-app update.
  * Analytics events tracking.
* Health:
  * Update SDK, Gradle and dependencies.
  * Update to JDK 21.
  * New unit test and static analysis workflows.
  * Pre-commit hook runs detekt and lint.

## 1.3.0

* Updates:
  * Disable user registration in test builds.
* Bug Fixes:
  * Fix tasbih haptic.
* Health:
  * Update dependency versions.

## 1.2.0

* New Features:
  * Tasbih feature.
  * 12 or 24 hour format support.
  * Real-time prayer UI update on completion.
* Bug Fixes:
  * Fixed status bar tint.
  * Fixed sunset time calculation with Asr.
* Health:
  * Update Kotlin, Gradle, and AGP versions.
  * Update dependencies.

## 1.1.0

* New Features:
  * Current prayer time feature.
  * Enhance SettingsScreen with language change.
* Updates:
  * Improved state management for all screens.
  * New API routes.
  * ErrorBottomSheet component and VM refactor.
* Health:
  * Update Gradle and AGP versions.
  * Update google services config file.
  * Init project with core and update dependencies.

## 1.0.3

* Bug Fixes:
  * Fixed Confirm button position in Select Region screen.

## 1.0.2

* Updates:
  * Changed http to https in API url.

## 1.0.1

* Bug Fixes:
  * Fixed base URL.

## 1.0.0

Initial release.
