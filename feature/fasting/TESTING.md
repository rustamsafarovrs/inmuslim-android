# Testing `:feature:fasting`

How to test, in general: [`docs/architecture.md#testing`](../../docs/architecture.md#testing).

```bash
./gradlew :feature:fasting:testDebugUnitTest              # JVM, runs in CI
./gradlew :feature:fasting:testDebugUnitTest --tests '*FastingScheduleTest'
```

## JVM tests (`src/test`)

| Test                  | Covers                                                                    |
|-----------------------|---------------------------------------------------------------------------|
| `FastingScheduleTest` | no fast outside Ramadan, the times and dates of both days, before the fast starts / the sun's progress / over from iftar, equal within a minute, the eve and the last day of Ramadan |

When the fast is shown, frozen at midnight or hidden is `HomeViewModel`'s job, tested in
`HomeViewModelTest`: see [`app`](../../app/TESTING.md).

## Not tested

- The composables (`FastingCard` and its parts): there are no Compose UI tests. Every state of the
  card has a preview in `FastingCard.kt`.

There are no instrumented tests.
