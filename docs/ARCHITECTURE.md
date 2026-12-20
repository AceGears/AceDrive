# Architecture

## Layers

```
:app                 Application, MainActivity, navigation shell, DI root
  |
:feature:dashboard   :feature:applibrary   :feature:settings      (ViewModel + Compose UI)
  |                         |                     |
  +------------+------------+---------------------+
               |                                  |
        :core:domain  <------  :core:data         :core:designsystem
        (pure Kotlin)          (Android impls)    (themes, components)
```

- **Domain** holds models, repository interfaces and all decision logic (`DrivingStateEvaluator`,
  `SafetyPolicy`, `AppClassifier`). It has no Android dependency, so it is tested on the JVM.
- **Data** implements the interfaces against Android (`DataStore`, `PackageManager`,
  `LocationManager`, battery broadcasts) and binds them with Hilt in `DataModule`.
- **Features** see only domain interfaces and the design system. They never import data classes,
  which keeps each feature replaceable and testable with fakes.
- **App** is the only module that knows about every other module.

Planned modules follow the same shape: `:feature:media`, `:feature:navigation`,
`:feature:communication`, `:feature:vehicle` (OBD-II), `:feature:automation`, `:feature:trips`,
`:feature:voice`, plus `:core:database` (Room) when trips and vehicle history arrive.

## State flow

Each screen has one `@HiltViewModel` exposing one immutable `UiState` as a `StateFlow`, built by
`combine`-ing repository flows and started with `SharingStarted.WhileSubscribed(5_000)`. When no
screen is observing, upstream sources (GPS, battery receiver) stop within five seconds, so the app
does no background work.

## Driving safety model

```
GPS speed samples --> DrivingStateEvaluator --> DrivingState --> SafetyPolicy --> UI
                                                 PARKED | DRIVING | UNKNOWN
```

- DRIVING as soon as a fresh sample is at or above 2.2 m/s (about 8 km/h).
- PARKED only after 20 continuous seconds below 1 m/s with no gap in the data, so a stop at lights
  does not unlock anything.
- UNKNOWN when there is no permission, no GPS hardware, or no sample in the last 10 seconds.
- `SafetyPolicy` treats UNKNOWN exactly like DRIVING. There is deliberately no manual override.

Today the policy locks video, game and browser apps and turns off decorative backdrops unless
PARKED. Every future distracting capability (video playback, layout editing, text entry) must be
added to `SafetyPolicy` and checked there.

Known limits: GPS gives no speed indoors or in tunnels (the app is then restricted, which is the
safe direction). A passenger cannot unlock parked features on a driver-visible screen; passenger
mode needs a display the platform reports as separate and is not built.

## Design system

A theme is an `AceThemeSpec`: palette, corner radius and cut, card material, backdrop, gauge
design, type family and tracking, label casing, and motion timing. `AceDriveTheme` exposes it as
`Ace.ui` and maps it onto Material 3 so stock components follow the theme. User and safety
modifiers are applied in the same place: high contrast rewrites the palette, reduced motion turns
`Ace.ui.motion()` into an instant change, text size scales the font density, and
`ambientEffects = false` (not parked) swaps any backdrop for a flat fill.

Fonts are system families only for now; bundling licensed typefaces is on the roadmap.

## Persistence

User settings live in one Preferences DataStore file with a corruption handler that falls back to
defaults. Favourites and hidden apps are stored as package-name sets. Backups are disabled
(`allowBackup=false`) until an explicit, encrypted export exists.

## Permissions in 0.1.0

| Permission | Why | If refused |
|---|---|---|
| `ACCESS_FINE_LOCATION` (and coarse) | GPS speed and driving state, foreground only | App stays restricted; speed shows a dash |

No INTERNET permission is declared.

## Build and CI

Single version catalogue (`gradle/libs.versions.toml`). GitHub Actions builds on every push to
`main`: domain unit tests, debug APK, unsigned release AAB. Artifacts are attached to the `latest`
pre-release; a log summary is pushed to the `ci-results` branch.
