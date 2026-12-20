# CLAUDE.md

Working rules for AceDrive. Read this before changing anything.

## What this project is

AceDrive is an independent in-car companion app for Android phones, tablets and Android-based
head units. Package `com.acegears.acedrive`. The full product specification is large; the
phased plan and current state are in `docs/ROADMAP.md`. Platform limits that shape every design
decision are in `docs/FEASIBILITY.md`. Read both before proposing a feature.

## Commands

```
./gradlew :core:domain:test      # fast JVM unit tests
./gradlew :app:assembleDebug     # debug APK
./gradlew :app:bundleRelease     # unsigned release AAB
```

CI (`.github/workflows/build.yml`) runs all three on every push to `main`, publishes the APK and
AAB as the `latest` pre-release, and force-pushes a summary to the `ci-results` branch
(`status.txt`, `errors.txt`, `tail.txt`). When you cannot build locally, push and then read that
branch: `git fetch origin ci-results && git show origin/ci-results:errors.txt`.

## Stack

Kotlin 2.1, Jetpack Compose (BOM), Material 3 underneath a custom design system, Coroutines and
Flow, Hilt (KSP), Preferences DataStore. Min SDK 26, target and compile SDK 35, JDK 17. Versions
live only in `gradle/libs.versions.toml`.

## Modules

| Module | Purpose | May depend on |
|---|---|---|
| `:core:domain` | Pure Kotlin: models, repository interfaces, safety and classification logic. No Android imports. | nothing |
| `:core:data` | Android implementations of domain interfaces, Hilt bindings, manifest permissions and `<queries>`. | domain |
| `:core:designsystem` | Themes, `AceDriveTheme`, shared composables. No business logic. | nothing |
| `:feature:*` | One screen area each: ViewModel plus composables. | domain, designsystem |
| `:app` | Application, activity, navigation shell, DI root. | everything |

Features never depend on `:core:data` or on each other. New capabilities start as an interface in
domain, an implementation in data, and a binding in `DataModule`.

## Non-negotiable rules

1. **Safety is decided in one place.** `SafetyPolicy` (domain) decides what each `DrivingState`
   allows. UI asks it; UI never decides on its own. `UNKNOWN` is always as strict as `DRIVING`.
   Never add a user override that unlocks parked-only features while moving.
2. **Never fabricate data.** No reading means `null` and the UI shows a dash or an explanation.
   This applies to speed, vehicle telemetry, battery and app capabilities alike.
3. **Never oversell integration.** An app that can only be launched is labelled "Launch only".
   Only claim a capability that is implemented and has been observed working.
4. **No dead controls.** Do not ship a button, toggle or setting that does nothing. If a feature
   is not built, it is not in the UI.
5. **Privacy first.** No INTERNET permission, analytics, ads or accounts in core. Every permission
   is requested at the moment it is needed, with the reason on screen, and the app must still work
   (restricted) when it is refused. Use targeted `<queries>`, never `QUERY_ALL_PACKAGES`.
6. **No circumvention.** Nothing that bypasses Android Auto, Android Automotive OS, OEM or legal
   driver-distraction restrictions. No copying of Android Auto code, branding or assets.
7. **No background work without a visible reason.** Sensors and receivers run only while observed
   (`SharingStarted.WhileSubscribed`). A foreground service needs a user-visible purpose.
8. **Keep working features working.** Do not remove or weaken existing behaviour or tests to make
   a new feature fit.

## Code conventions

- State flows down as an immutable `UiState` from a `@HiltViewModel` via `StateFlow`; events go up
  as function calls. Collect with `collectAsStateWithLifecycle`.
- Colours, shapes, type and motion come from `Ace.ui` / `MaterialTheme`. No hard-coded colours in
  features. Animations use `Ace.ui.motion()` so reduced motion is honoured automatically.
- Touch targets are at least 48 dp; primary driving controls at least 56 dp.
- Layouts adapt at 720 dp width (rail and two columns above, bar and one column below). Check
  phone portrait, phone landscape and a 1280x720 head unit before calling UI work done.
- Every failure a user can hit gets a short, actionable message. A non-essential failure must
  never crash the app: catch at the data boundary and surface a state.
- Comments explain why, not what. Public domain types get KDoc.
- New logic in domain gets unit tests in the same change.

## Definition of done

A feature is done when: CI is green; domain logic has tests; it has been run on a device or
emulator; refused permissions and missing hardware were tried; and `docs/ROADMAP.md` and the
compatibility matrix are updated. State plainly whether validation was on real hardware, an
emulator, or by compilation only. Code that has only been compiled is not "validated".

## Things that will bite you

- `LocationListener` must be an explicit `object`, not a lambda: below API 30 its other methods
  are abstract and a lambda crashes when a provider is toggled.
- Dynamic receivers need `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)` on API 34+.
- Package visibility (API 30+): an intent you want to query must be listed in
  `core/data/src/main/AndroidManifest.xml` `<queries>` or results come back empty.
- Many apps declare no category, so `AppClassifier` cannot recognise every video app. Known
  packages are listed there; extend the list rather than loosening the policy.
- GPS reports no speed indoors, so the app is in `UNKNOWN` (restricted) at a desk. That is by
  design; test parked mode outdoors or with emulator GPS routes.
