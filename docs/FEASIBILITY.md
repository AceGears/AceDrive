# Technical feasibility and compatibility

Assessed December 2026 against Google's Android for Cars documentation
(developer.android.com/training/cars and the car app quality guidelines) and the public Android
SDK. Platform rules change; re-check the linked pages before starting each phase. Nothing here has
yet been tested in a vehicle.

## 1. Where AceDrive can run

| Target | What it is | AceDrive support |
|---|---|---|
| Android phone or tablet (standalone) | Ordinary Android device on a mount | **Full.** The primary target. |
| Generic Android head unit | Aftermarket unit running ordinary Android (often an old version, no Play services) | **Full app, hardware-dependent extras.** Runs as a normal app. Steering-wheel buttons arrive as media key events if the unit maps them. Vehicle data over the unit's proprietary CAN bridge is not available through any public API. |
| Android Auto (phone projecting to a car) | Google's projection system | **Restricted by platform policy.** Android Auto does not display arbitrary app screens. Third parties get only: media (via a media browser service), messaging (via notifications), and templated navigation, point-of-interest, IoT and weather apps built with the Car App Library. AceDrive's dashboard, themes, app library and widgets cannot be shown there. A later phase may expose AceDrive's own media playback to Android Auto; nothing more is possible. |
| Android Automotive OS (cars with Google built-in) | Android running natively in the car | **Partial, separate build, Play review.** Apps are limited to supported categories and reviewed for driver distraction. Video and browser apps are parked-only. Communication apps are not supported. A general launcher/dashboard replacement is not a supported category, so AceDrive as designed cannot be distributed there; individual pieces (media, a templated companion) could be. |
| Manufacturer-specific systems (non-Android) | QNX, Linux, etc. | **Technically unavailable.** |

Consequences for the specification:

- "Wired and wireless connection to vehicle infotainment" is not something a third-party app can
  provide. Projection is done by Android Auto itself. AceDrive can *detect* a car (Bluetooth device
  connected, USB power, Android Auto running) and react to it, but cannot project itself.
- "Broader third-party app support than Android Auto" is achievable only on the device's own
  screen (standalone and Android head-unit modes), where AceDrive can launch any installed app.

## 2. Working with other apps

| Capability | Mechanism | Status |
|---|---|---|
| Discover and launch installed apps | Launcher intent query with targeted `<queries>` | **Fully supported** (built) |
| See what is playing and control it (any app with a media session) | `MediaSessionManager` + `MediaController`; needs the user to grant notification access | **Fully supported**, permission-dependent |
| Browse another app's library (playlists, albums) | `MediaBrowser` connection to its service | **Dependent on third party.** Many apps (Spotify, YouTube Music and others) only accept connections from allow-listed callers such as Android Auto. Expect it to work for some apps and be refused by others. |
| Hand a destination to a navigation app | `google.navigation:` / `geo:` intents, app-specific deep links | **Fully supported** for apps that accept them |
| Show another app's turn-by-turn instructions in the dashboard | No public API. Parsing navigation notifications is fragile and breaks without notice | **Restricted / not planned as a promise.** May be offered as best-effort for specific apps, clearly labelled. |
| AceDrive's own maps, routing, traffic, speed limits | Needs a map SDK and data: OpenStreetMap-based (MapLibre + offline routing) is free; traffic needs a paid or keyed service | **Dependent on third-party data.** Large project in its own right; offline OSM is the only route that keeps the "no API keys" goal. Live traffic cannot meet that goal. |
| Read incoming messages aloud and reply by voice | Notification listener + `RemoteInput` replies (the same mechanism Android Auto uses) | **Fully supported** for apps that post messaging-style notifications; permission-dependent |
| Calls: dial, answer, in-call UI | Dialling via intent is simple. Full call control needs the default-dialer role (`InCallService`) | **Partial.** Dial and contacts are straightforward; answering and in-call UI require the user to make AceDrive the default phone app, which most will not. |
| Show two apps side by side | AceDrive cannot embed other apps' screens (that API is system-only). It can ask Android to open an app next to itself in split-screen | **Dependent on hardware/OS.** Works where the device supports multi-window. |
| Picture-in-picture for other apps | Controlled by each app | **Not controllable** by AceDrive. Its own video player can use PiP. |
| Stop the driver opening video apps | AceDrive refuses to launch them unless parked | **Partial by nature.** It cannot stop someone leaving AceDrive and opening the app directly. On a phone, AceDrive is a safer front end, not an enforcement system. |

## 3. Vehicle data

| Data | Source | Status |
|---|---|---|
| Speed | GPS | **Fully supported** outdoors (built). OBD speed can supplement it later. |
| RPM, coolant temp, load, fuel level, voltage, trouble codes | ELM327-compatible OBD-II adapter over Bluetooth Classic, BLE or Wi-Fi | **Dependent on hardware.** Standard PIDs work on most petrol and diesel cars since ~2001 (EU) / 1996 (US); each car supports a different subset. Read-only. |
| Fuel consumption, range | Derived from OBD (MAF or fuel rate) | **Partial.** Estimates only; accuracy varies by vehicle. |
| EV battery state, charging | Manufacturer-specific PIDs | **Mostly unavailable** generically; per-model work. |
| Tyre pressure | Manufacturer-specific | **Technically unavailable** through standard OBD-II. |
| Vehicle data on Android Automotive OS | `CarPropertyManager` with per-property permissions | **Restricted.** Many properties are OEM-privileged. |
| Speed limits | Map data (OpenStreetMap `maxspeed`) | **Dependent on third-party data**; coverage is uneven. |

## 4. Voice

| Capability | Mechanism | Status |
|---|---|---|
| Speech-to-text | `SpeechRecognizer`; on-device recognition on Android 12+ where the device provides it | **Dependent on device.** Many head units have no recogniser installed. |
| Text-to-speech | `TextToSpeech` | **Fully supported** where a TTS engine is installed |
| Wake word | Needs a bundled on-device model and a foreground microphone service | **Partial.** Possible with an open-source engine; costs battery, needs explicit opt-in, and adds app size. |
| Command understanding | Local grammar/intent matching | **Fully supported** for a fixed command set; open-ended "natural language" would need a model or a cloud service. |

## 5. Policy constraints (Google Play)

- `QUERY_ALL_PACKAGES`, background location, accessibility services and default-handler roles are
  restricted and reviewed. AceDrive avoids the first three by design.
- Notification access is permitted with clear in-app disclosure of what is read and why.
- Driver-distraction rules apply to any build distributed for Android Auto or Android Automotive OS.
- Sideloaded builds for personal head units are not subject to Play review, but the safety rules in
  this project apply regardless.

## 6. Summary matrix for the specification's feature areas

| Spec area | Phone/tablet | Android head unit | Android Auto | AAOS |
|---|---|---|---|---|
| Dashboard, widgets, themes | Full | Full | Restricted | Restricted |
| App library and launching | Full | Full | Restricted | Restricted |
| Media control of other apps | Full (permission) | Full (permission) | n/a (system does it) | Restricted |
| Own audio player | Full | Full | Possible (media service) | Possible (media app) |
| Own video player | Parked only | Parked only | Unavailable | Parked only, reviewed |
| Navigation hand-off | Full | Full | n/a | n/a |
| Own turn-by-turn navigation | Third-party data | Third-party data | Possible (templates) | Possible (templates) |
| Messaging read/reply | Full (permission) | Hardware-dependent (needs a SIM/phone link) | n/a (system does it) | Unavailable |
| Calls | Partial | Hardware-dependent | n/a | Unavailable |
| OBD-II | Hardware-dependent | Hardware-dependent | n/a | Restricted |
| Voice | Device-dependent | Device-dependent | n/a | Restricted |
| Automation | Full | Partial (fewer triggers) | n/a | Restricted |
| Split-screen | OS-dependent | OS-dependent | Unavailable | Unavailable |

"n/a" means the platform already provides this itself and offers no extension point.
