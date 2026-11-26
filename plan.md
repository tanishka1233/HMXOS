# HMX Home — Phase 0 Product Discovery, Image Analysis & Complete Development Plan

**Document status:** **Phase 0 approved by the project owner (2026-11-26).** This is the approved planning baseline; implementation has **not** started.
**Date:** 2026-11-26
**Repository inspected:** `/mnt/sdcard/AIProjects/HMXOS`
**Deliverable:** this file only (`plan.md`). No application source, Gradle, XML, manifest, or CI files were created or modified.

### Phase 0 approval summary

All 14 open questions from the original §22 have been answered and approved by the project owner. The full decision record is in **§22**; the approved decisions are:

| Q | Approved decision |
|---|---|
| 1 | HMX Pulse, HMX Control and Ambient Display are separate future HMX OS projects, **outside HMX Home**. |
| 2 | Version 1 scope approved, including deferral of folders, static app shortcuts and third-party widgets. |
| 3 | The supplied HMX OS moodboard PNG is the **approved design reference**. |
| 4 | Create **original** HMX wallpapers inspired by the moodboard; **do not redistribute** the supplied image. |
| 5 | Application ID `com.hmxos.home`; app label `HMX Home`. |
| 6 | `minSdk 26` (Android 8.0). Verify the actual device Android version with ADB before compatibility sign-off. |
| 7 | Four home-screen columns and four dock icons. |
| 8 | One initial home page; maximum five pages. |
| 9 | Dark theme by default, with a light-theme toggle in V1. |
| 10 | Recent searches stored locally and clearable. |
| 11 | V1 distribution through sideloaded APK only. |
| 12 | Weather/network features deferred to V2 and require explicit user opt-in. |
| 13 | Proposed performance targets accepted as measurement goals; revise only after actual OPPO A38 measurements. |
| 14 | Project owner confirms OPPO A38 device access for testing. |

**Still unverified by design:** the device's actual Android version and all ColorOS-specific behavior remain **[Unverified]** until checked with ADB / on-device testing (Q6, Q14). Phase 1 is **not** authorized by this update; it requires a separate instruction to begin.

### Status legend used throughout this document

| Label | Meaning |
|---|---|
| **[Confirmed]** | Explicitly decided by the project owner in the Phase 0 brief. |
| **[Approved]** | Decided by the project owner in the final Phase 0 approval (see §22); no longer open. |
| **[Proposed]** | Recommendation from this plan, retained as the approved baseline unless later revised. |
| **[Unverified]** | Plausible but not yet proven on the real OPPO A38 / ColorOS device. Must be validated with ADB / on-device testing before compatibility sign-off. |

---

## 1. Project overview

HMX OS is a long-term vision for an original Android experience layered on top of the existing ColorOS installation. **HMX Home** is its first component and, for the foreseeable future, the only one that can be built as a normal (non-root, non-system) Android application: a genuine **HOME launcher** that the user selects as their default home app.

**Repository state at planning time:**

- The repository root contains exactly one file: `8e4e95c582988096cc5c4c347697d5396a6e6ba13eb6b74a0186ab336b5ce456.png`.
- No Kotlin, Java, XML, Gradle, manifest, README, or GitHub Actions files exist.
- No Git repository metadata was found in the working directory.
- Therefore, this plan starts from a true blank slate; there is no prior architecture or code to preserve.

**Scope boundary — critical:** this plan deliberately separates what a third-party launcher can actually do from what belongs to Android SystemUI. A normal launcher cannot replace the lock screen, notification shade, quick settings, status bar, or control center. Several panels in the reference image depict SystemUI-level concepts; they are recorded as HMX OS aspiration, **not** as HMX Home launcher features.

```mermaid
flowchart LR
    V[HMX OS long-term vision] --> H[HMX Home - real launcher app]
    V --> S[SystemUI-level concepts - NOT a launcher]
    H --> H1[Home screen]
    H --> H2[App drawer]
    H --> H3[Search]
    H --> H4[Gestures inside home]
    H --> H5[Native HMX widgets]
    H --> H6[AppWidgetHost - later]
    H --> H7[Customization + Settings]
    S --> S1[HMX Pulse - notifications]
    S --> S2[HMX Control - quick settings]
    S --> S3[Ambient Display - lock screen]
    S1 -. requires SystemUI / root / OEM partnership .-> X[Out of scope]
    S2 -. requires SystemUI / root / OEM partnership .-> X
    S3 -. requires SystemUI / root / OEM partnership .-> X
```

---

## 2. What we are building

An original Android home application, installed and selected like any other launcher, with:

- its own **visual identity** derived from the HMX direction (obsidian/porcelain/graphite + glacier teal/amber/cobalt/rose),
- a **home screen** with HMX signature clock, date, app shortcuts, dock, wallpapers, pages and native HMX widgets,
- an **app drawer** backed by `LauncherApps`,
- a fast **local search** experience,
- **in-home gestures** that coexist with ColorOS system gestures,
- **folders and shortcuts** after the core is stable,
- **native Android widget hosting** (`AppWidgetHost`) in a later phase,
- a **customization system** and **settings**,
- a lightweight **MVVM + Jetpack Compose** architecture built from scratch with no forked launcher code.

The application will be a single Android app with one primary launcher Activity. Everything is local; no account, backend, telemetry, or network dependency is required for Version 1.

---

## 3. Product vision and goals

### Vision
Give an OPPO A38 user a calm, premium, fast home experience with a distinct HMX identity — without requiring root, a custom ROM, or replacement of ColorOS SystemUI.

### Target users
1. **The project owner / enthusiast** who wants an original, controllable home experience and is willing to sideload APKs.
2. **Privacy-conscious users** who want a launcher that does not phone home, collect data, or request intrusive permissions.
3. **Low-end-device users** who value fast startup and low memory over visual effects.

### Problems solved
- Stock ColorOS home feels generic and visually busy relative to the HMX direction.
- Existing launchers are heavy, ad-supported, network-dependent, or visually derivative.
- A launcher must feel instant on a 4 GB-class Helio G85 device; many do not.

### Product principles **[Confirmed + Proposed]**
- Original HMX identity; no copying another launcher's UI, code, or branding.
- Premium minimalism: strong typography, deliberate spacing, restrained accent color.
- Smooth but lightweight motion; no continuous blur, no parallax stacks, no live wallpapers in V1.
- Minimal permissions and zero hidden network communication.
- Every feature must justify its cost in memory, startup time, and complexity.

### Success criteria (proposed, to be measured — not claims)
- User can set HMX Home as default and return to it reliably with the Home key/gesture.
- Cold start to an interactive home screen ≤ 1.5 s on the OPPO A38 (target; measure first).
- App drawer of ~100 apps scrolls without sustained jank.
- No dangerous permissions requested in V1.
- No foreground service, no polling, no background wakeups in V1.

---

## 4. Target device and constraints

| Item | Value / constraint | Source / status |
|---|---|---|
| Device | OPPO A38 | **[Confirmed]** brief |
| Model | CPH2579 | **[Confirmed]** brief |
| SoC | MediaTek Helio G85 | **[Confirmed]** brief |
| RAM | Low (entry-level); optimize aggressively | **[Confirmed]** brief |
| Android | "Android 15 environment" — actual device OS must be verified with `adb shell getprop ro.build.version.release` | **[Confirmed]** intent / **[Unverified]** device state |
| Existing OS | ColorOS (OEM skin, OEM gestures, OEM battery manager) | **[Confirmed]** |
| Root | Not available; non-root only | **[Confirmed]** |
| IDE / agent | OpenCode on a mobile-first workflow | **[Confirmed]** |
| Build | Gradle wrapper; builds run in GitHub Actions cloud, not on the phone | **[Confirmed]** |
| Language / UI | Kotlin + Jetpack Compose, Material 3 only where sensible, no XML layouts | **[Confirmed]** |
| Architecture | Lightweight MVVM; no unnecessary dependencies | **[Confirmed]** |
| Persistence | Room only if genuinely needed | **[Confirmed]** |

**Implications:** no heavy local Gradle work; keep the build fast and the dependency graph small; design for `targetSdk 35` edge-to-edge and for OEM gesture/battery behavior; validate everything on the real device because emulators do not reproduce ColorOS. `minSdk 26` is **[Approved Q6]**; the device's **actual Android version and ColorOS compatibility remain [Unverified]** until verified with ADB and on-device testing (device access confirmed in **Q14**).

---

## 5. Reference image analysis

### 5.1 Exact file found and inspected

| # | Exact path | Format | Dimensions | Size |
|---|---|---|---|---|
| 1 | `/mnt/sdcard/AIProjects/HMXOS/8e4e95c582988096cc5c4c347697d5396a6e6ba13eb6b74a0186ab336b5ce456.png` | PNG, 8-bit RGB, non-interlaced | 1536 × 1024 | ~1,816,733 bytes |

No other image files (PNG/JPG/JPEG/WEBP) or design documents were found anywhere in the repository. The image was opened and visually inspected; it is the **approved HMX design reference** **[Approved Q3]**.

### 5.2 What the image actually is

It is a **composite moodboard / marketing board**, not a single launcher screenshot. It contains a branding panel, four phone mockups across the top, four smaller phone mockups along the bottom, and a large wallpaper art panel on the right. All mockups share one coherent visual language.

### 5.3 Panel-by-panel observations

| Panel | Observed content | Relevance to HMX Home |
|---|---|---|
| Top-left brand panel | "HMX OS" wordmark; tagline "A new mobile experience"; four menu rows with small line icons: **Spatial Home**, **HMX Pulse**, **Morph Engine**, **Ambient Display**; near-black background with a teal light-wave sweep at the bottom. | Brand voice and feature-name vocabulary. "Spatial Home" ≈ pages/home concept; "Morph Engine" ≈ customization; "Pulse"/"Ambient" are SystemUI concepts. |
| Top phone 2 — home | Status bar `10:24`, signal, `82%`. Top-left text `Wed, 22 Jan` with `HMX OS` beneath. Top-right glassy weather card: cloud icon, `24°`, `Pune`. Center: large **circular clock** showing `10` over `24` with a short teal underline. Lower: rounded media card "Eclipse / HMX Music" with previous / pause / next controls. Bottom dock: four circular/rounded icons (phone, messages, camera-like, camera). Abstract silver/teal flowing-wave wallpaper. Gesture pill at bottom. | **Primary home-screen reference.** Signature circular clock, date block, dock, graphite cards, restrained teal accent. Weather and live media require permissions/SystemUI (see §11). |
| Top phone 3 — "Pulse" | **Light theme** screen titled `Pulse`; tabs `All / Activity / Media / System`; stacked cards: `HMX_OS_Update.zip` (1.2 GB / 2.4 GB · 12 MB/s with progress bar), `Eclipse` (HMX Music) with tiny equalizer, `Project Build Complete` (GitHub Actions · now), `Battery Optimised` (3 apps restricted). | Shows a notification/activity-center concept and the **light theme** treatment. This is SystemUI territory; only its card typography and light-theme palette can inspire in-app/settings UI. |
| Top phone 4 — "HMX Control" | Title `HMX Control`, gear icon. Wi‑Fi tile `HMX_5G Connected` with teal/amber gradient, Bluetooth tile `On`, bright slider, row of circular toggles (airplane, DND, rotation, flashlight), amber media card "Eclipse" with transport controls. | Quick-settings/control-center concept — **cannot be implemented by a launcher**. Gear icon and tile/card visual language can inspire the launcher's settings and preference tiles. |
| Bottom phone 1 — ambient | `10:24`, `Wed, 22 Jan`, circular watch-like clock with dotted ring and small cyan points, `82%` battery indicator, black dotted wallpaper. | Clock-style exploration; reinforces circular time display as an HMX signature. Lock-screen/ambient behavior is out of launcher scope. |
| Bottom phone 2 — wallpapers | Screen titled `Wallpapers`, tabs `Static / Dynamic / Live / HMX` (HMX selected as a white pill), 2×2 thumbnails: silver waves, teal waves, amber/orange, white marble. | Wallpaper picker reference. V1 can implement Static + an original "HMX" set; Dynamic/Live deferred. |
| Bottom phone 3 — "Morph Engine" | Screen titled `Morph Engine`; large preview of gray/silver flowing wave wallpaper named `Aether`; color swatches teal (selected), orange, blue, rose. | Customization/theme engine reference: wallpaper + accent recoloring. Maps cleanly to HMX Home customization settings. |
| Bottom phone 4 — "Ambient" | Screen titled `Ambient`; 2×2 grid of style cards: digital clock, analog clock, world map, wave. | Style-picker reference. Maps to clock/widget style selection inside launcher settings, not to lock screen. |
| Right panel | Large abstract silver/white wave wallpaper with amber glow and the `HMX OS` wordmark. | Wallpaper art direction. **Do not ship or redistribute the supplied artwork as an app asset**; create original HMX artwork inspired by the direction **[Approved Q4]**. |

### 5.4 Design language extracted

- **Foundation:** near-black obsidian fields, porcelain white text, graphite card surfaces.
- **Accent:** glacier teal is the primary active/selection accent; amber, cobalt and rose appear as secondary configurable accents.
- **Typography:** geometric sans-serif; light weight for large numerals and hero text, medium for labels; high contrast; generous line spacing.
- **Shapes:** circles (time dial, toggles), large-radius rounded rectangles (cards, tiles), pills (tabs, sliders), one thin teal underline as a signature detail.
- **Depth:** subtle gradients and hairline borders, slight translucency in cards; **no strong real-time blur** in the launcher interpretation (performance constraint).
- **Spacing:** generous outer margins; centered hero clock; evenly spaced dock; breathable cards.
- **Imagery:** flowing metallic/liquid wave abstracts with teal or amber light.
- **Hierarchy:** date small at top-left → clock hero in center → contextual card above dock → dock at bottom.

### 5.5 Limitations of the reference

- It is a concept board, not a measured spec: exact colors, typeface, dp sizes and icon set are unknown. Hex values in §6 are **visual estimates**, not sampled values.
- It depicts several products/screens that a launcher cannot implement (Pulse, HMX Control, Ambient lock screen).
- It does not show an app drawer, search UI, folder UI, settings list, or widget-add flow; HMX must design those consistently from the established language.
- Treat it as identity guidance, not as permission to reuse another product's art or identity.

---

## 6. Visual design specification

### 6.1 Proposed palette **[Proposed; visually estimated — refine before coding]**

| Role | Proposed value | Usage |
|---|---|---|
| Obsidian (bg) | `#08090B` | Home background, dark theme base |
| Graphite surface | `#1B1D21` / `#222428` | Cards, tiles, dialogs |
| Graphite border | `#2E3136` | Hairline card borders |
| Porcelain | `#F2F3F5` | Primary text on dark, light-theme background |
| Muted | `#9BA0A8` | Secondary text |
| Glacier teal | `#2FD4C4` | Primary accent: active tab, clock underline, selection |
| Amber | `#F2A65A` | Secondary accent / warm gradient |
| Cobalt | `#4C7DF0` | Secondary accent |
| Rose | `#F0607E` | Secondary accent |
| Light theme surface | `#ECEDEF` | Pulse-like light surfaces |

Accent is user-selectable among the four accents **[Proposed]**; teal is the default. Accent changes must not require recomposing the entire home screen (provide accent via a small derived state / stable tokens).

### 6.2 Typography **[Proposed]**
Use a single geometric sans family (system default such as Roboto/Inter-like, no downloaded font in V1 to keep startup fast).

| Role | Size | Weight | Notes |
|---|---|---|---|
| Hero clock numerals | 72–96 sp | Light (300) | Circular clock widget; teal underline |
| Date / greeting | 14–16 sp | Regular/Medium | Top-left |
| Card title | 16 sp | Medium | App/media cards |
| Card subtitle | 12–13 sp | Regular | Muted color |
| Section title | 20–24 sp | Medium | Drawer/Settings headers |
| Label / tab | 12–14 sp | Medium | Selected tab uses accent |

### 6.3 Spacing, shape, motion
- **Spacing scale:** 4 / 8 / 12 / 16 / 24 / 32 dp; home outer margin 20–24 dp; dock bottom padding respects system gesture insets.
- **Corner radii:** cards 20–24 dp, dock icons 16–20 dp (circular where the reference uses circles), tabs/pills 999 dp.
- **Elevation:** minimal; prefer hairline borders and subtle gradient over shadows.
- **Motion:** 120–200 ms ease-out for panel transitions; 80–120 ms for press states; no blur, no parallax, no springPhysics-heavy effects on low-end. Respect `fadeIn`/`fadeOut` scale if desired but keep GPU cost low.
- **Themes:** dark is default; light theme mirrors the "Pulse" panel and must be tested for contrast **[Proposed]**.

### 6.4 Component vocabulary
`HmxCard` (rounded graphite surface), `HmxTile` (quick preference tile in settings), `HmxClockDial` (signature circle + underline), `HmxDockIcon`, `HmxSearchBar`, `HmxTabRow`, `HmxAccentSwatch`, `HmxToggleRow`, `HmxEmptyState`. All implemented as original Compose composables in `ui/components`.

### 6.5 Wallpaper art
Bundled original static wallpapers in the "HMX" family (silver waves, teal waves, amber wave, marble-ish light) should be **newly created** for this project; the supplied moodboard PNG must not be redistributed as an app asset. Live/dynamic wallpapers are deferred because of memory and battery cost.

---

## 7. User experience and navigation

### 7.1 Launcher navigation model **[Proposed]**
One main Activity (`HomeActivity`) hosts a Compose root with a lightweight screen/overlay state machine. Keeping a single Activity makes returning Home fast and avoids multi-Activity transition cost on the Helio G85.

```mermaid
stateDiagram-v2
    [*] --> Home
    Home --> Drawer: swipe up / drawer button
    Home --> Search: swipe down / search bar
    Home --> EditMode: long press blank area
    Home --> Settings: gear / long-press menu
    Drawer --> Search: type in drawer search field
    Drawer --> Home: back / swipe down / tap Home
    Search --> Home: back / clear
    EditMode --> Home: Done
    Settings --> Home: back
    Drawer --> AppInfo: long press > App info
    Search --> AppLaunch: tap result
    AppLaunch --> Home: system Home key
```

### 7.2 Home screen zones
1. **Top zone (status-bar inset respected):** left `Wed, 22 Jan` + small `HMX OS` label; right a compact settings affordance. Weather slot is *reserved but empty* in V1 **[Proposed]** (no network/location permission).
2. **Hero zone:** centered `HmxClockDial` — signature circular clock with teal underline.
3. **Context zone:** one native HMX card (V1: compact search/quick-launch card; later: optional media card behind opt-in permission).
4. **Dock zone:** 4 default app shortcuts (Phone, Messages, Browser, Camera) **[Proposed]**; configurable in Settings.
5. **Pages:** horizontal paging between home pages; first launch has one page; pages can be added/removed in edit mode or Settings (max 5 proposed).

### 7.3 App drawer
- Vertical `LazyVerticalGrid`, alphabetical by default, fast alphabet jump bar, search field pinned at top.
- Tap launches via `LauncherApps.startMainActivity`. Long-press opens a contextual menu (App info, Add to Home — V1.1, shortcuts — V1.1).
- Empty state when no apps match: "No apps found" with a Clear search action.

### 7.4 Search
- Local-only app search: normalized substring match on app label, with recent queries stored locally.
- Keyboard interaction: auto-focus search field, IME action **Search**, results update on each keystroke from an in-memory app list (no disk/DB reads per keystroke).
- No web search, no network lookups in V1.

### 7.5 Gestures and ColorOS coexistence

```mermaid
flowchart TD
    T[Touch on home] --> E{Inside screen-edge exclusion zone?}
    E -->|Yes| S[Do not consume - let ColorOS handle]
    E -->|No| G{Detected gesture}
    G -->|Swipe up from lower centre| D[Open drawer]
    G -->|Swipe down from upper centre| Q[Open search]
    G -->|Horizontal drag| P[Change page]
    G -->|Long press| M[Edit mode]
    G -->|Double tap blank| Q
    G -->|Tap| L[Launch / expand]
```

- Reserve ~24 dp on left/right edges and all system-bar/gesture-nav insets; never register global edge listeners.
- Use `pointerInput` with platform touch slop; do **not** request Accessibility or Overlay permission.
- ColorOS may own some edge swipes; all gesture mappings must be verified on device and made individually disableable in Settings **[Proposed]**.

### 7.6 First launch, empty states, editing
- First launch: brief onboarding sheet explaining (1) HMX Home is a launcher, (2) how to set it as default via the system role dialog, (3) basic gestures. No account, no sign-in.
- Before default role is granted: app still opens as a normal app, shows a "Set as default home" call-to-action; app discovery still works for local preview.
- Empty home page: shows the clock and a subtle "Long press to add apps" hint.
- Edit mode: drag to reorder shortcuts, remove to drawer, resize/move native HMX cards, add page; a Done button commits to DataStore.

---

## 8. Complete feature specification

Status key: **V1** = Version 1 essential; **V1.1** = next incremental release; **Later** = larger future work; **Out** = not a launcher capability.

### A. Home screen

| Feature | Detail | Status |
|---|---|---|
| Clock and date | Custom Compose circular clock + date line; live ticking via `LocalTime`/`Flow` with minute granularity | V1 |
| Signature clock styles | Default circular digital with teal underline; compact and analog styles | V1 (default), V1.1 (more styles) |
| App shortcuts | Dock + grid shortcuts, tap to launch, drag reorder in edit mode | V1 |
| Layout | Pages via `HorizontalPager`, configurable columns (4/5), grid/dock padding | V1 |
| Customizable elements | Toggle date, clock, search card, dock visibility | V1 |
| Wallpapers | Bundled original static set + system wallpaper picker | V1 |
| Native HMX widgets | Clock/date/search card rendered in Compose (not AppWidget) | V1 |
| Third-party AppWidgetHost | Add/resize/move/remove native Android widgets | V1.1 (Phase 6) |
| Weather card | Needs network + location permission | V2, explicit opt-in only **[Approved Q12]** |
| First-launch experience | Onboarding + default-role prompt + empty state | V1 |
| Page management | Add/remove/reorder pages, default page index | V1 (basic), V1.1 (reorder polish) |

### B. App drawer

| Feature | Detail | Status |
|---|---|---|
| Installed app discovery | `LauncherApps.getActivityList(null, user)` + `Callback` for install/remove/change | V1 |
| Grid / list | `LazyVerticalGrid` (4/5 columns); list mode optional later | V1 |
| Alphabetical sorting | Locale-aware label sort; A–Z fast jump bar | V1 |
| App launching | `startMainActivity` with UserHandle and source bounds | V1 |
| Search / filter | Local filter field shared with Search module | V1 |
| App info / uninstall shortcut | `startAppDetailsActivity` (no extra permission) | V1 |
| App shortcuts (long-press) | `LauncherApps.getShortcuts` when role held | V1.1 |
| Work profile / private space | `getProfiles`, profile badges | Later (needs verification) |
| Hidden apps | User-configurable hide list | V1.1 |

### C. Search

| Feature | Detail | Status |
|---|---|---|
| Fast app search | In-memory normalized substring match; debounce-free | V1 |
| Keyboard interaction | Auto-focus, IME Search action, insets-aware results | V1 |
| Results | Grid of matching apps with icon + label; launch on tap | V1 |
| Recent searches | Local list, clearable, toggle in Settings | V1 |
| Web / contact / web-app search | Network or sensitive providers | Out (V1) |

### D. Gestures

| Feature | Detail | Status |
|---|---|---|
| Swipe up | Open app drawer | V1 |
| Swipe down | Open search | V1 |
| Horizontal swipe | Change home page | V1 |
| Long press | Enter edit mode / app context menu | V1 |
| Double tap | Open search (blank area) | V1 |
| Gesture customization | Per-gesture enable/disable, sensitivity | V1 (enable/disable), V1.1 (sensitivity) |
| Conflict prevention | Edge/system-inset exclusion, no accessibility/overlay | V1 |

### E. Folders and shortcuts

| Feature | Detail | Status |
|---|---|---|
| Create / rename folder | Edit mode drag one icon onto another | V1.1 |
| Add / remove apps | Drag in/out, remove from folder | V1.1 |
| Reorder shortcuts | Drag and drop with stable ordering | V1 (grid), V1.1 (cross-page) |
| Static app shortcuts | `ShortcutInfo` via `LauncherApps` when role held | V1.1 |
| Pinned shortcut requests | `ACTION_CONFIRM_PIN_SHORTCUT` confirmation UI | Later |

### F. Widgets

| Feature | Detail | Status |
|---|---|---|
| Native HMX widgets | Clock, date, search card (Compose) | V1 |
| Android AppWidgetHost | Stable host ID, `AppWidgetHostView` in `AndroidView` | V1.1 |
| Add widget | System picker (`ACTION_APPWIDGET_PICK`) / bind flow | V1.1 |
| Configure / resize / move / remove | Provider config activity, size options, grid placement, `deleteAppWidgetId` | V1.1 |
| Widget compatibility limits | Some providers crash/blank on OEM skins; defensive host view | V1.1 |
| Memory / perf controls | Limit widget count (proposed 8), no live-update polling by launcher | V1.1 |

### G. Customization

| Feature | Detail | Status |
|---|---|---|
| Wallpaper | Bundled HMX set + `ACTION_SET_WALLPAPER` | V1 |
| Icons / icon size | 3 sizes; no third-party icon-pack engine in V1 | V1 (size), Later (packs) |
| Grid configuration | Columns 4/5, row density | V1 |
| Typography | Clock style / label density | V1 (limited) |
| Colors | Dark/light theme + 4 accents | V1 |
| Drawer configuration | Sort order, column count | V1 |
| Animation settings | Reduce motion toggle | V1.1 |
| Morph Engine-style advanced theme | Wallpaper-derived accent extraction | Later |

### H. Settings

| Feature | Detail | Status |
|---|---|---|
| Appearance | Theme, accent, wallpaper | V1 |
| Home screen | Clock/date/search card toggles, grid, pages, dock apps | V1 |
| App drawer | Sort, columns, hidden apps (hidden apps V1.1) | V1 |
| Search | Recent searches toggle/clear | V1 |
| Gestures | Enable/disable mapping | V1 |
| Widgets | Widget list/management | V1.1 |
| Backup and restore | Local export/import via SAF only, no network | Later |
| About HMX Home | Version, licenses, default-home status | V1 |
| Set as default home | `RoleManager` request + instructions | V1 |

### 8.1 Feature priority table

| Feature | Priority | Complexity | Version | Dependencies |
|---|---|---|---|---|
| HOME role + default selection | P0 | Medium | V1 | Manifest role qualification, RoleManager |
| Home screen shell + insets | P0 | Medium | V1 | Compose, Android 15 edge-to-edge handling |
| Signature clock + date | P0 | Low | V1 | Compose only |
| App discovery via LauncherApps | P0 | Medium | V1 | `<queries>`, role for shortcuts |
| App drawer grid + sort | P0 | Medium | V1 | App discovery |
| App launch | P0 | Low | V1 | `startMainActivity` |
| Local search | P0 | Low–Medium | V1 | In-memory app list |
| Dock + shortcut reorder | P0 | Medium | V1 | Home persistence |
| Static wallpapers | P1 | Low | V1 | Original assets, `SET_WALLPAPER`/picker |
| Theme + accent customization | P1 | Low–Medium | V1 | Design tokens, DataStore |
| Settings screens | P1 | Medium | V1 | Customization, persistence |
| Swipe up/down + long press + paging | P0 | Medium | V1 | Home shell, gesture exclusion rules |
| First-run onboarding | P1 | Low | V1 | RoleManager |
| Folders | P2 | High | V1.1 | Drag-drop, persistence |
| App shortcuts (static) | P2 | Medium | V1.1 | Default-role `hasShortcutHostPermission` |
| Third-party AppWidgetHost | P2 | High | V1.1 | System picker/bind flow, config activities |
| Hidden apps | P2 | Low | V1.1 | Drawer filter |
| Reduce-motion setting | P2 | Low | V1.1 | Animation tokens |
| Work profile support | P3 | Medium–High | Later | `getProfiles`, verification on device |
| Weather card | P3 | Medium | Later | Network + location opt-in |
| Live media card | P3 | High | Later | Notification-listener opt-in |
| Backup / restore | P3 | Medium | Later | SAF, stable schema |
| Dynamic/live wallpapers | P3 | High | Later | Performance budget |
| HMX Pulse / Control / Ambient | P4 | N/A | Out of launcher scope | SystemUI/root/OEM |
| Icon packs | P3 | High | Later | Icon-pack protocol |

---

## 9. Version 1 scope

### In scope (V1)
- Real HOME launcher integration and default-role request.
- Home screen with top date/settings, signature circular clock, native HMX search/quick card, dock, 1–5 pages, static original wallpapers.
- App drawer with all installed apps, A–Z sort, fast jump bar, app info.
- Local app search with recent queries.
- Core gestures: swipe up, swipe down, horizontal paging, long-press edit mode, double-tap search; per-gesture enable/disable.
- Drag reorder and remove of home shortcuts; basic page add/remove.
- Customization: dark/light theme, four accents, icon size, grid columns, wallpaper, clock style (limited), widget/card visibility.
- Settings with all V1 entries above; About; "Set as default home".
- DataStore-based persistence; no Room.
- JUnit unit tests + manual on-device verification; GitHub Actions producing a debug APK artifact.

### Explicitly out of V1
- Folders, static app shortcuts, pinned-shortcut requests.
- Third-party `AppWidgetHost` widgets (only native Compose HMX widgets ship).
- Weather, live media controls, notifications, quick settings, control center, lock screen/ambient display.
- Network access, accounts, analytics, telemetry, accessibility service, overlay, notification listener, location, `QUERY_ALL_PACKAGES`, foreground services.
- Icon packs, live wallpapers, work/private profiles, backup/restore.

**Rationale:** V1 proves the launcher identity, correctness and performance on a low-memory device. Widgets and folders are the two highest-complexity/highest-risk modules; they follow once the base is measured and stable.

---

## 10. Future feature roadmap

| Release | Theme | Contents |
|---|---|---|
| V1.1 | Depth | Folders, static app shortcuts, hidden apps, reduce-motion setting, gesture sensitivity, cross-page drag, more clock styles. |
| V1.2 | Widgets | Full `AppWidgetHost`: system picker/bind, config activity, resize/move/remove, widget cap, defensive rendering, widget settings. |
| V2 | Ecosystem | Icon packs, backup/restore via SAF, work-profile support, optional weather (network opt-in), optional media card (notification-listener opt-in with clear explanation). |
| Later / separate product | HMX SystemUI | Pulse, HMX Control and Ambient Display can only be built as SystemUI/OEM-level work (root, ROM, or partner integration). They are **not** promises of HMX Home. |

---

## 11. Android technical feasibility

All claims below were checked against official Android documentation during Phase 0 (developer.android.com reference pages for `RoleManager`, `LauncherApps`, `AppWidgetManager`, `AppWidgetHost` guide, `<queries>`, `MediaSessionManager`, Android 15 behavior changes, and background activity starts).

| Capability | Verified approach | Limitation / risk |
|---|---|---|
| Become default HOME | Declare a HOME-capable activity, check `RoleManager.isRoleAvailable(ROLE_HOME)`, then `startActivityForResult(createRequestRoleIntent(ROLE_HOME))`; check `isRoleHeld`. Role added API 29. | Requires user consent; cannot be forced. Qualification requirements come from the AndroidX Role library and must be satisfied in the manifest. **[Unverified]** ColorOS may present its own "Default apps" flow. |
| Discover installed apps | `LauncherApps.getActivityList(null, UserHandle)` returns launchable `ACTION_MAIN`/`CATEGORY_LAUNCHER` activities; `registerCallback` observes changes; `getProfiles()` for profiles. | Add `<queries>` with MAIN/LAUNCHER intent signature for any `PackageManager` lookups. Do **not** use `QUERY_ALL_PACKAGES`. Hidden/private profiles need `ACCESS_HIDDEN_PROFILES` + HOME role — out of V1. |
| Launch apps | `LauncherApps.startMainActivity(component, user, sourceBounds, options)`. | Android's background-start rules explicitly allow launches initiated by the launcher app; still use user-initiated calls only. |
| App shortcuts | `hasShortcutHostPermission()` is granted to the current/default launcher; then `getShortcuts(...)`, `startShortcut(...)`. | Returns false when role not held; guard all calls. V1.1 only. |
| App info | `LauncherApps.startAppDetailsActivity(...)`. | OEM settings screens vary. |
| Widgets | `AppWidgetHost` with a stable host ID; `allocateAppWidgetId()`, `deleteAppWidgetId()`, `AppWidgetHostView` inside `AndroidView`; pass size options via `updateAppWidgetOptions`/`updateAppWidgetSize`; honor `AppWidgetProviderInfo` min sizes and config activity. | `bindAppWidgetIdIfAllowed()` needs `BIND_APPWIDGET` (signature/privileged, not grantable to a normal third-party app) or user-enabled binding. For a non-system launcher, use the **system picker** `ACTION_APPWIDGET_PICK` and, when needed, `ACTION_APPWIDGET_BIND` consent activity; do not declare `BIND_APPWIDGET`. **[Unverified]** ColorOS picker behavior must be device-tested. Widgets are V1.1. |
| Wallpaper | `WallpaperManager` / `ACTION_SET_WALLPAPER`; bundled static images set via `setBitmap`/`setStream` with the normal `SET_WALLPAPER` permission. | Live wallpapers are heavy; defer. Do not ship the supplied moodboard as an asset. |
| Gestures | Compose `pointerInput` recognizers with platform touch slop; `WindowInsets` for status/gesture-nav; keep edge exclusions. | ColorOS owns some edge gestures; no Accessibility/Overlay permission. Device-test. |
| Media controls | `MediaSessionManager.getActiveSessions(...)` requires `MEDIA_CONTENT_CONTROL` (signature) **or** an enabled `NotificationListenerService`. | Notification-listener access is a sensitive permission; excluded from V1. |
| Weather | Requires network and location (or a data provider). | Excluded from V1; deferred to V2 with explicit user opt-in **[Approved Q12]**; no hidden network calls. |
| Lock screen / status bar / notification shade / quick settings / control center | SystemUI/OEM privileged components. | **Impossible for a non-root third-party launcher.** Pulse, HMX Control, Ambient Display are out of scope. |
| Android 15 (API 35) | Edge-to-edge enforced for `targetSdk 35`; handle `WindowInsets`, transparent bars, cutout `ALWAYS`; splash-screen cutout crash requires core-splashscreen ≥ 1.2.0-alpha01 or explicit cutout mode; `PendingIntent` creator (API 35) and sender (API 34) BAL opt-ins; Kotlin `List.removeFirst()` collision with `compileSdk 35`/lower `minSdk` — use `removeAt(...)`; updated non-SDK restrictions. | No foreground services planned, so FGS timeouts are not a concern. StrictMode unsafe-intent checks recommended in debug. |
| ColorOS specifics | OEM battery optimization, gesture ownership, role UI, widget picker and icon theming may diverge from AOSP. | All such behavior is **[Unverified]** and must be validated on the CPH2579 in Phases 1–2. Do not use hidden APIs. |

### 11.1 Permission policy (V1)
Requested in manifest: none dangerous. Possibly `SET_WALLPAPER` (normal) if setting bundled wallpapers programmatically; otherwise use the system picker with no permission. `<queries>` intent declaration is a manifest visibility declaration, not a runtime permission.

Explicitly **not** requested: `INTERNET`, `ACCESS_FINE_LOCATION`, `READ_EXTERNAL_STORAGE`, `QUERY_ALL_PACKAGES`, `BIND_ACCESSIBILITY_SERVICE`, `SYSTEM_ALERT_WINDOW`, `BIND_NOTIFICATION_LISTENER_SERVICE`, `PACKAGE_USAGE_STATS`, device admin, or `BIND_APPWIDGET`.

---

## 12. Technical architecture

### 12.1 Key decisions **[Approved as the Phase 0 baseline]**

| Decision | Choice | Rationale |
|---|---|---|
| Modules | **Single `:app` module**, layered by packages | Small project, fast cloud builds, minimal boilerplate; multi-module adds cost without benefit at this size. Revisit only if build time or test isolation becomes a real problem. |
| UI | Jetpack Compose only; Material 3 components only where they fit; custom HMX tokens elsewhere | Reference identity is not stock Material; avoid heavy M3 surfaces where they fight the design. |
| Architecture | Lightweight MVVM: Composable → ViewModel (`StateFlow<UiState>`) → UseCase → Repository → data source | Familiar, testable, no extra framework. |
| DI | Manual `AppContainer` in `HmxHomeApplication` | Hilt/Koin add build cost and generated code; unjustified for this size. |
| Navigation | Small sealed-screen/overlay state machine in one Activity | Avoids Navigation Compose dependency and multi-Activity overhead; revisit if settings tree grows. |
| Persistence | DataStore Preferences + versioned JSON (**kotlinx.serialization**) | No Room needed for a handful of pages/settings; one small, well-understood dependency. |
| App list cache | In-memory `StateFlow<List<LauncherApp>>` refreshed from `LauncherApps.Callback` | Avoids disk/DB work per recomposition or keystroke. |
| Icons | In-repo `Drawable`→`ImageBitmap` bridge with bounded `LruCache` | Avoids image-loading library; control memory explicitly. |
| Widgets (V1.1) | `AppWidgetHost` bridged via `AndroidView`; host state persisted with widget IDs | Only View-based API available for RemoteViews. |
| Build | Gradle Kotlin DSL, version catalog, `compileSdk/targetSdk 35`, `minSdk 26` **[Approved Q6]** | Modern toolchain; the device's actual Android version and ColorOS compatibility remain **[Unverified]** until ADB / on-device checks. |

```mermaid
flowchart TB
    subgraph UI["UI layer (Compose)"]
      A[HomeActivity]
      B[HomeScreen / HmxClockDial / Dock]
      C[DrawerScreen]
      D[SearchOverlay]
      E[SettingsScreen]
      F[EditMode]
    end
    subgraph DOMAIN["Domain layer"]
      G[Models: LauncherApp, HomePage, HomeItem, HmxSettings]
      H[UseCases: LoadApps, SortApps, SearchApps, HomeLayout, LaunchApp]
    end
    subgraph DATA["Data layer"]
      I[AppRepository - LauncherApps gateway]
      J[HomeRepository + SettingsRepository - DataStore]
      K[WidgetRepository - V1.1]
    end
    subgraph PLATFORM["Android platform APIs"]
      L[RoleManager]
      M[LauncherApps / PackageManager]
      N[AppWidgetHost / AppWidgetManager - V1.1]
      O[WallpaperManager]
      P[WindowInsets / pointerInput]
    end
    A --> B & C & D & E & F
    B & C & D & E & F --> H
    H --> G
    H --> I & J & K
    I --> M & L
    J --> Q[(DataStore)]
    K --> N
    E --> O
    B --> P
```

### 12.2 Error handling
- All platform calls that can throw (`LauncherApps` when user locked, missing activity, widget provider crash) wrapped in `runCatching` and mapped to sealed `Result` outcomes.
- App removed between list render and tap → show a short message and refresh the app list; never crash.
- Widget host errors → show a graceful "Widget unavailable" placeholder with remove action (V1.1).
- Missing/corrupt DataStore JSON → fall back to defaults and self-heal on next write.
- Debug builds enable StrictMode with `detectUnsafeIntentLaunch()`.

### 12.3 Testing architecture
- `src/test`: pure JVM unit tests for sorting, search normalization, layout serialization/migration, gesture mapping.
- `src/androidTest`: Compose UI tests with fake repositories injected through `AppContainer`; run on device/emulator, not on CI initially.
- Launcher integration: on-device scripted checks via `adb` + manual role selection; widget matrix on real device.
- All test doubles live in a `testFixtures`-style package inside the single module to avoid a second module.

### 12.4 Build configuration **[Proposed]**
- Gradle wrapper committed; JDK 17 (or 21 if AGP requires) on CI; Kotlin 2.x + Compose compiler aligned via version catalog.
- `compileSdk/targetSdk 35`, `minSdk 26` **[Approved Q6]**, `versionCode/versionName` in one place.
- Build types: `debug` (CI artifact), `release` (signing configured later via GitHub secrets).
- Lint enabled; `lintDebug` in CI. R8 shrinker for release only.
- No Firebase, no crash SDK, no ads, no analytics.

---

## 13. Proposed repository structure

Proposed only — **no files below were created**.

```text
HMXOS/
├── plan.md                              # this document
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/
│   ├── wrapper/
│   └── libs.versions.toml
├── .github/workflows/android.yml         # later phase, not created in Phase 0
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml       # HOME activity, <queries>, role qualification
        │   ├── java/com/hmxos/home/      # approved applicationId: com.hmxos.home (Q5)
        │   │   ├── HmxHomeApplication.kt  # AppContainer / manual DI
        │   │   ├── MainActivity.kt        # HOME launcher activity
        │   │   ├── launcher/
        │   │   │   ├── HomeRoleManager.kt
        │   │   │   ├── LauncherAppsGateway.kt
        │   │   │   ├── AppChangeCallback.kt
        │   │   │   └── IconLoader.kt
        │   │   ├── domain/
        │   │   │   ├── model/            # LauncherApp, HomePage, HomeItem, Settings
        │   │   │   └── usecase/          # LoadApps, SortApps, SearchApps, HomeLayout, LaunchApp
        │   │   ├── data/
        │   │   │   ├── repository/       # AppRepository, HomeRepository, SettingsRepository
        │   │   │   ├── local/            # DataStore, serializers, migrations
        │   │   │   └── widget/           # WidgetRepository, HmxAppWidgetHost (V1.1)
        │   │   ├── ui/
        │   │   │   ├── theme/            # Color tokens, Type, Shapes, Motion
        │   │   │   ├── components/       # HmxCard, HmxClockDial, HmxDockIcon, etc.
        │   │   │   ├── home/             # HomeScreen, HomeViewModel, EditMode
        │   │   │   ├── drawer/           # DrawerScreen, DrawerViewModel
        │   │   │   ├── search/           # SearchOverlay, SearchViewModel
        │   │   │   ├── settings/         # SettingsScreen, SettingsViewModel
        │   │   │   └── navigation/       # Screen state + back handling
        │   │   └── util/                 # Logging, Result helpers, insets helpers
        │   └── res/
        │       ├── values/               # strings, themes (no layout XML)
        │       ├── drawable-nodpi/       # original HMX wallpapers (no copied art)
        │       └── mipmap-*/             # HMX Home launcher icon (original)
        ├── test/                         # JVM unit tests + fakes
        └── androidTest/                  # Compose UI + launcher integration tests
```

No XML **layouts** will be written; `AndroidManifest.xml`, `strings.xml`, `themes.xml` and resource declarations are unavoidable platform files and are outside the "no XML layouts" rule.

---

## 14. Data and state management

### 14.1 Entities **[Proposed]**

```kotlin
// conceptual only - no code written in Phase 0
LauncherApp(label, componentName, packageName, userHandle, iconKey)
HomePage(id, index, items: List<HomeItem>)
HomeItem(kind: AppShortcut | Folder | NativeWidget | AppWidget, id, x, y, spanX, spanY, payload)
HmxSettings(theme, accent, iconSize, columns, dockApps, gestureFlags, searchFlags, clockStyle)
```

### 14.2 Persistence
- Single DataStore Preferences file with versioned keys: `settings_json`, `home_json`, `recent_searches_json`, `schema_version`.
- JSON serialization via `kotlinx.serialization`; a ` migrate(oldVersion, json)` function handles future schema changes.
- Widget IDs stored as integers alongside placement; on restore, verify with `AppWidgetManager.getAppWidgetInfo` and drop stale IDs.
- No SQL, no Room: the data is small, flat, and read once at startup.

### 14.3 State flow
- `AppRepository` exposes `StateFlow<List<LauncherApp>>`, refreshed from `LauncherApps.Callback` on install/remove/update and once at startup.
- Each screen's ViewModel exposes immutable `UiState` + `onEvent(...)`; events are sealed interfaces.
- Home layout held in `HomeRepository` as `StateFlow<HomeState>`; edit-mode operations produce a new immutable state and persist on Done.
- Search keeps query in ViewModel state; results derived with `derivedStateOf` over the in-memory app list to minimize recomposition.
- Accent/theme tokens come from a single settings `StateFlow` provided at the Compose root.

### 14.4 Back/state restoration
- Activity recreation restores from DataStore; process death loses only transient UI (open drawer/search), which is acceptable.
- Do not persist search text across sessions unless it is part of recent searches.

---

## 15. Permissions and privacy

| Permission / capability | V1? | Reason |
|---|---|---|
| HOME role (`ROLE_HOME`) | Yes | Core launcher identity; user-granted via system dialog |
| `SET_WALLPAPER` (normal) | Maybe | Only if setting bundled wallpapers programmatically; system picker avoids it |
| `<queries>` MAIN/LAUNCHER | Yes | Package visibility, not a runtime permission |
| `INTERNET` | No | No network features in V1 |
| Location | No | Weather deferred |
| Notification listener | No | Media card deferred; sensitive |
| Accessibility / Overlay | No | Not needed; gestures are in-app only |
| `QUERY_ALL_PACKAGES` | No | `LauncherApps` + `<queries>` suffice |
| Storage / media | No | Bundled assets only |
| Foreground service | No | No background work |

**Privacy commitments:** no data collection, no analytics, no advertising SDK, no hidden network communication, no clipboard reading, no contacts access. Recent searches and layout stay on device in app-private DataStore. Backup/restore, if added later, uses user-initiated SAF export/import with no cloud transfer. Permission explanations will be plain-language and shown only when a permission is actually needed.

---

## 16. Performance strategy

All numbers below are **approved measurement goals (Q13), not measured results**. They must be measured on the CPH2579; revise only after actual device measurements.

| Metric | Proposed target | Measurement method |
|---|---|---|
| Cold start to interactive home | ≤ 1.5 s target, ≤ 2.0 s acceptable | `adb shell am start -W`, Perfetto trace, Macrobenchmark |
| App discovery (cold, ~100 apps) | ≤ 300 ms | Instrumented timing in debug build |
| Search result latency after keystroke | ≤ 100 ms | In-memory derivation, trace |
| Drawer scroll frame time | p95 ≤ 16.7 ms at 60 Hz | `dumpsys gfxinfo frametime`, Perfetto |
| Idle PSS memory | ≤ ~90 MB (proposed ceiling) | `adb shell dumpsys meminfo <pkg>` |
| Idle 10 min memory growth | ≤ 5 MB | Repeated `dumpsys meminfo` samples |
| APK size (debug) | ≤ 8 MB (proposed) | CI artifact inspection |
| Background wakeups | 0 | `dumpsys alarm`, battery historical stats |

**Techniques:**
- Single Activity; no heavy `Application.onCreate` work; initialize DataStore asynchronously.
- `LazyVerticalGrid`/`LazyColumn` with stable keys and `contentType`; avoid unstable lambdas; hoist state; use `derivedStateOf`.
- Cap and trim icon `LruCache` on `onTrimMemory`; decode icons at target density; never hold full-resolution bitmaps.
- No real-time blur, no `GraphicsLayer` overuse, no infinite animations; reduce-motion option later.
- No WorkManager polling, no alarms, no foreground service, no receivers beyond package/profile callbacks.
- Widget cap and defensive rendering in V1.1; unbind/delete IDs when removed.
- Baseline profile may be added after V1 if startup measurement justifies it.

**Graceful degradation:** on low memory, drop icon cache first, then collapse to fewer visible cards; never crash on missing app/widget.

---

## 17. Testing strategy

### 17.1 Test layers
- **Unit (JVM):** app sort/locale normalization, search matching, DataStore JSON round-trip and migration, gesture mapping rules, layout placement math.
- **Compose UI (androidTest):** home renders clock/date/dock; drawer lists apps from fake repository; search filters; settings toggle persists; edit-mode reorder. Use injected fakes via `AppContainer`.
- **Launcher integration (device):** set as default via role dialog, press Home returns to HMX Home, app launch works, install/uninstall updates drawer, app shortcuts guarded when role lost.
- **Widgets (V1.1, device):** add system widget through picker, config activity, resize/move/remove, provider crash fallback, memory after 10 widgets.
- **Gestures (device):** each mapping enabled/disabled, edge exclusion vs ColorOS gestures, no accidental back/notification-shade conflicts.
- **Performance/memory:** as specified in §16.
- **OPPO A38 matrix:** dark/light theme, 3-button vs gesture navigation, low-battery saver on/off, reboot, app upgrade, role switch away and back.

### 17.2 CI test scope
GitHub Actions cloud runners will run **compile + unit tests + lint + debug APK assembly** only. Emulator/instrumented and performance tests require the physical device and are run manually (or via a future self-hosted runner). No test result will be claimed as passing until it has actually executed.

---

## 18. CI/CD and release strategy

### 18.1 Workflow **[Proposed]**
```mermaid
flowchart LR
    A[Push / PR on OpenCode mobile workflow] --> B[GitHub Actions checkout]
    B --> C[Set up JDK + Gradle cache]
    C --> D[./gradlew assembleDebug testDebugUnitTest lintDebug]
    D --> E[Upload APK artifact + test reports]
    E --> F[Download APK on phone via GitHub]
    F --> G[Install + manual device verification]
    G --> H{Merge after review?}
    H -->|Yes| I[Tag release; future signed release build via secrets]
```

### 18.2 Rules
- Gradle wrapper is the single build entry point; no local heavy builds on the phone.
- CI uses `./gradlew --no-daemon` with standard GitHub-hosted runners; cache Gradle dependencies.
- Debug APK uploaded as an artifact for every push/PR; release signing keys stored as GitHub encrypted secrets and never committed.
- Version name/code in one `build.gradle.kts` block; release notes generated from accepted phases.
- V1 distribution is **sideloaded APK only** **[Approved Q11]**; Play Store is a later decision.

---

## 19. Development phases

Overview (ordering respects technical dependencies; widgets are deliberately after the stable core):

```mermaid
gantt
    title HMX Home development roadmap
    dateFormat YYYY-MM-DD
    axisFormat %Y-%m
    section Foundation
    Phase 0 Planning           :done, p0, 2026-11-26, 7d
    Phase 1 Project + HOME role :p1, after p0, 14d
    section V1 core
    Phase 2 Home UI             :p2, after p1, 21d
    Phase 3 Drawer + launch     :p3, after p2, 14d
    Phase 4 Search              :p4, after p3, 10d
    Phase 5 Gestures/folders    :p5, after p4, 14d
    section V1.1/V1.2
    Phase 6 Widgets             :p6, after p5, 21d
    Phase 7 Customization/Settings :p7, after p6, 14d
    section Hardening
    Phase 8 Perf + compatibility :p8, after p7, 14d
    Phase 9 Release prep        :p9, after p8, 7d
```

> Dates are illustrative sequencing only **[Proposed]**; no schedule was approved.

### Phase 0 — Product planning and design specification (this document)
- **Objective:** understand product, reference image, constraints; produce `plan.md`.
- **Features:** none (planning only).
- **Approach:** repository/image inspection, official-doc verification, architectural decision record.
- **Dependencies:** all 14 questions in §22 approved by the project owner.
- **Files changed:** `plan.md` only.
- **Risks:** design reference is now approved; device OS version and ColorOS compatibility remain **[Unverified]** until ADB / on-device testing (device access confirmed in Q14).
- **Testing:** none.
- **Done:** `plan.md` complete and approved.

### Phase 1 — Android project foundation + real HOME launcher integration
- **Objective:** buildable APK that appears in the system launcher picker and can become default HOME.
- **Features:** Gradle/Kotlin/Compose setup, manifest with HOME activity + `<queries>`, RoleManager flow, minimal placeholder home, app container, CI workflow skeleton.
- **Approach:** single module; `HomeActivity` with `Intent.ACTION_MAIN`/`CATEGORY_LAUNCHER` + `CATEGORY_HOME`; `RoleManager.isRoleAvailable/isRoleHeld/createRequestRoleIntent`; edge-to-edge with `enableEdgeToEdge()` and insets.
- **Dependencies:** decisions on applicationId/minSdk; official role qualification requirements.
- **Files:** settings/build gradle files, manifest, `HmxHomeApplication`, `MainActivity`, `HomeRoleManager`, basic CI workflow.
- **Risks:** ColorOS role UI differences; role qualification mismatch; Android 15 cutout/splash crash.
- **Testing:** CI assemble + unit smoke; device: role request, Home key returns to app, reboot persistence.
- **Done:** debug APK installs; HMX Home selectable as default; returns reliably via Home.

### Phase 2 — Main home screen UI
- **Objective:** HMX visual identity on device.
- **Features:** date/HMX label, signature circular clock, search/quick card, dock, pages, wallpaper application, design tokens, empty states.
- **Approach:** Compose root with `HorizontalPager`, `HmxClockDial`, `HmxDockIcon`, icon loader with LruCache, DataStore schema v1, `HomeViewModel`.
- **Dependencies:** Phase 1; original wallpaper assets; theme decisions.
- **Files:** `ui/theme`, `ui/components`, `ui/home`, `data/local`, `launcher/IconLoader`, wallpaper resources.
- **Risks:** icon memory spikes; insets overlap on ColorOS; night mode inconsistency.
- **Testing:** Compose UI tests with fakes; device visual check in dark/light, 3-button/gesture nav.
- **Done:** home screen matches the reference language; pages and wallpaper work; no jank in static view.

### Phase 3 — App drawer and application launching
- **Objective:** discover and launch installed apps.
- **Features:** `LauncherAppsGateway`, app list StateFlow, `LazyVerticalGrid`, A–Z sort + jump bar, app info, install/uninstall callbacks.
- **Approach:** repository over `LauncherApps.getActivityList`/`registerCallback`; locale-aware sort in domain; `startMainActivity` on tap; `startAppDetailsActivity` on long-press menu.
- **Dependencies:** Phase 2; `<queries>`; role for later shortcuts.
- **Files:** `launcher/LauncherAppsGateway`, `data/repository/AppRepository`, `domain/usecase/LoadApps|SortApps|LaunchApp`, `ui/drawer`.
- **Risks:** package visibility gaps; OEM-hidden apps; icon density mismatch.
- **Testing:** unit tests for sort/launch mapping; device: install/uninstall reflected, all expected apps visible.
- **Done:** drawer lists apps correctly and launches them from home and drawer.

### Phase 4 — Search experience
- **Objective:** fast local app search.
- **Features:** search overlay, auto-focus keyboard, IME action, results, recent searches, clear action.
- **Approach:** in-memory derived state; DataStore for recents; insets-aware layout.
- **Dependencies:** Phase 3 app list.
- **Files:** `ui/search`, `domain/usecase/SearchApps`, settings entries for recents.
- **Risks:** keyboard/insets on ColorOS; recomposition on every keystroke.
- **Testing:** unit tests for normalization; UI test for filter/clear; device keyboard flow.
- **Done:** search returns correct apps within target latency; recents persist and can be cleared.

### Phase 5 — Gestures, folders, and shortcuts
- **Objective:** natural navigation and organization while coexisting with ColorOS.
- **Features (V1 slice):** swipe up/down, paging, long-press edit mode, double-tap, gesture enable/disable; shortcut drag reorder. **Folders + static app shortcuts are V1.1** within this phase's later slice.
- **Approach:** `pointerInput` recognizers with edge exclusion; edit-mode state; guarded `hasShortcutHostPermission()`; folder model in HomeItem.
- **Dependencies:** Phases 2–4; default role for shortcuts.
- **Files:** `ui/home/EditMode`, `ui/navigation`, `domain/usecase/HomeLayout`, gesture settings.
- **Risks:** gesture conflicts with ColorOS; drag-drop complexity on low-end; role-loss shortcut failures.
- **Testing:** device gesture matrix; unit tests for gesture/layout mapping; role-loss simulation.
- **Done (V1 slice):** all core gestures work, can be disabled, and do not trigger ColorOS actions accidentally; shortcuts reorder and persist.

### Phase 6 — Native widget support (V1.1)
- **Objective:** host third-party Android widgets safely.
- **Features:** `AppWidgetHost`, system picker/bind flow, config activity, resize/move/remove, widget cap, persistence.
- **Approach:** stable host ID; `AndroidView` wrapping `AppWidgetHostView`; options/size updates; defensive error UI.
- **Dependencies:** Phases 2/5; verified ColorOS picker behavior; **no `BIND_APPWIDGET` declaration**.
- **Files:** `data/widget`, widget picker activity result handling, widget settings, host-state persistence.
- **Risks:** provider crashes/blank RemoteViews; bind consent UX; memory spikes; resize math.
- **Testing:** real-device widget matrix; memory benchmark; uninstall-provider behavior.
- **Done:** add/configure/resize/move/remove at least two common widgets without crash or leak.

### Phase 7 — Customization and settings (V1 base in Phase 2, completed here)
- **Objective:** full user control surface.
- **Features:** appearance, home, drawer, search, gestures, widgets (V1.1), About, backup later.
- **Approach:** settings screens bound to `SettingsRepository`; theme/accent tokens at Compose root.
- **Dependencies:** all prior phases.
- **Files:** `ui/settings`, `data/repository/SettingsRepository`, migrations.
- **Risks:** too many options on a small screen; inconsistent light theme.
- **Testing:** UI tests for toggles; device verification that settings survive process death.
- **Done:** every shipped setting is reachable, persists, and affects the UI as described.

### Phase 8 — Performance optimization and compatibility testing
- **Objective:** meet §16 targets on the OPPO A38.
- **Features:** startup profiling, cache trimming, recomposition fixes, ColorOS compatibility pass.
- **Approach:** Perfetto/gfxinfo/meminfo measurements; fix measured regressions only; no speculative micro-optimization.
- **Dependencies:** feature-complete V1/V1.1 build.
- **Files:** targeted across UI/data; no new modules.
- **Risks:** targets unmet on device; OEM behavior changes after update.
- **Testing:** full §16 + §17 device matrix.
- **Done:** all proposed targets either met with evidence or explicitly revised and approved.

### Phase 9 — Release preparation
- **Objective:** distributable, documented build.
- **Features:** release signing config, versioning, README, license/asset attribution, release notes, final CI validation.
- **Dependencies:** Phase 8 sign-off; signing secrets decision.
- **Files:** build config, CI workflow, README, asset notices.
- **Risks:** sideload install blocked by OEM; missing asset attribution.
- **Testing:** clean checkout → CI → install on device → smoke test.
- **Done:** reproducible release artifact from a clean clone; owner approval to publish.

---

## 20. Phase-by-phase acceptance criteria

| Phase | Definition of done (checklist) |
|---|---|
| 0 | `plan.md` exists; reference image path recorded; all §22 approvals complete; no code files changed. |
| 1 | APK builds in CI; HMX Home appears in default-home picker; setting it default persists across reboot; Home key returns to app; edge-to-edge insets correct on Android 15. |
| 2 | Home shows date, signature clock, dock, pages and wallpaper; visuals reviewed against reference in dark + light; no crash on rotation/process death; icon memory bounded. |
| 3 | Drawer lists all visible installed apps with correct labels/icons; A–Z + jump bar work; tap launches app; install/uninstall updates list within one callback cycle. |
| 4 | Search filters instantly, respects keyboard insets, IME action works, recents persist and clear; no per-keystroke disk I/O. |
| 5 (V1) | Every enabled gesture behaves as mapped; disabled gestures do nothing; edge swipes remain with ColorOS; shortcut reorder persists; no Accessibility/Overlay permission requested. |
| 6 (V1.1) | Widgets add via system picker/bind, configure, resize, move, remove; stale IDs cleaned; no crash/leak with unavailable providers; widget count capped. |
| 7 | All settings reachable and persistent; theme/accent changes apply globally; About shows default-role state. |
| 8 | Every §16 metric has a recorded measurement on CPH2579; targets met or formally revised; ColorOS matrix passes. |
| 9 | Clean-clone CI produces signed/installable artifact; README + asset attribution complete; owner approves distribution. |

---

## 21. Risks and limitations

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Reference image belongs to another product's identity | Medium | High | Use it only as visual direction; create original art, icons, copy and implementation **[Approved Q3/Q4]** |
| Owner expects Pulse / Control Center / Ambient in launcher | Low | High | Explicitly excluded from HMX Home as separate HMX OS projects **[Approved Q1]** |
| ColorOS blocks or alters HOME role flow | Medium | High | Test Phase 1; provide manual instructions; no workaround via hidden APIs |
| Widget bind path fails on ColorOS | Medium | Medium | Keep widgets V1.1; test picker/bind on device; graceful fallback UI |
| Low-memory jank from icons/widgets | High | Medium | LruCache cap, density-aware decoding, lazy grids, widget cap, measured targets |
| Gesture conflicts with ColorOS edge gestures | High | Medium | Edge exclusion zones, per-gesture disable, device matrix |
| Package visibility hides some apps | Medium | Medium | `<queries>` MAIN/LAUNCHER; verify on device; avoid QUERY_ALL_PACKAGES |
| Media/weather features requested without permissions | Medium | Medium | Explain API constraints; keep opt-in and out of V1 |
| Android 15 edge-to-edge/cutout/splash issues | Medium | Medium | Handle insets; upgrade core-splashscreen; set cutout ALWAYS |
| `compileSdk 35` Kotlin collection collision | Medium | Low | Use `removeAt` instead of `removeFirst/removeLast`; lint NewApi |
| Performance targets unachievable on device | Medium | Medium | Measure first; revise targets with evidence; simplify features if needed |
| CI cannot run instrumented/performance tests | Certain | Low | Keep CI to compile/unit/lint; run device tests manually and record results |
| ApplicationId / package naming conflict | Low | Medium | Decide in §22 before Phase 1 |
| No device access during planning | Certain | Low | All device-dependent claims explicitly marked **[Unverified]** |

### Hard limitations (non-negotiable)
- No root, no SystemUI replacement, no secure lock screen, no notification shade, no control center from a launcher.
- No signature-level permissions (`BIND_APPWIDGET`, `MEDIA_CONTENT_CONTROL`) for a normal app.
- No guaranteed background execution; none is needed.
- No shipped third-party code or copied identity.

---

## 22. Phase 0 decisions — all approved

All 14 questions were answered and approved by the project owner on **2026-11-26**. Every item below has status **Approved**; there are no open questions from Phase 0. Items that depend on the physical device remain marked **[Unverified]** in the technical sections until ADB and on-device testing are performed (Q6, Q14).

| # | Phase 0 question | Approved decision | Status |
|---|---|---|---|
| 1 | Confirm that **HMX Pulse, HMX Control and Ambient Display are out of scope** for HMX Home (SystemUI-level). | They are **separate future HMX OS projects, outside HMX Home**. Not launcher features. | **Approved** |
| 2 | Confirm the **V1 scope** in §9, especially deferring third-party widgets, folders and app shortcuts to V1.1. | **Version 1 scope approved**, including deferral of folders, static app shortcuts and third-party widgets. | **Approved** |
| 3 | Is the supplied PNG the **intended design reference**? | The supplied HMX OS moodboard PNG is the **approved design reference**. | **Approved** |
| 4 | May we create **original HMX wallpaper art** inspired by the reference rather than shipping the supplied image? | **Create original HMX wallpapers inspired by the moodboard. Do not redistribute the supplied moodboard image.** | **Approved** |
| 5 | Final **applicationId / package name** (proposed `com.hmxos.home`) and app label `HMX Home`. | Application ID **`com.hmxos.home`**; app label **`HMX Home`**. | **Approved** |
| 6 | **minSdk** (proposed 26) and confirm the device's actual Android version via `adb`. | **`minSdk 26` (Android 8.0)**. Verify the actual device Android version using ADB **before device compatibility sign-off**. | **Approved** (device version **[Unverified]**) |
| 7 | Default **grid columns** (4 vs 5) and dock size (4 vs 5). | **Four home-screen columns and four dock icons.** | **Approved** |
| 8 | Default number of **home pages** on first launch. | **One initial home page, maximum five pages.** | **Approved** |
| 9 | Ship **light theme in V1** or dark-only first? | **Dark theme by default with a light-theme toggle in V1.** | **Approved** |
| 10 | Should **recent searches** persist in V1? | **Recent searches stored locally and clearable.** | **Approved** |
| 11 | Is **sideload-only distribution** acceptable for V1 (no Play Store)? | **V1 distribution through sideloaded APK only.** | **Approved** |
| 12 | Should any **network feature** (weather) ever be allowed, and only with explicit opt-in? | **Weather/network features deferred to V2 and require explicit user opt-in.** | **Approved** |
| 13 | Are the proposed **performance targets** in §16 acceptable as goals? | **Accept proposed performance targets as measurement goals. Revise only after actual OPPO A38 measurements.** | **Approved** |
| 14 | Who performs **on-device verification** during Phases 1–8, and when is the CPH2579 available? | **Project owner confirms OPPO A38 device access for testing.** | **Approved** |

---

## Final note for this phase

This document is the approved Phase 0 planning baseline. **No application code, Kotlin/Java/XML layout files, Gradle files, AndroidManifest.xml, GitHub Actions workflow, dependency installation, file deletion, branch change, or commit was performed.** Phase 0 is approved and all §22 decisions are recorded; **Phase 1 has not started** and requires a separate authorization to begin implementation. The device's actual Android version and ColorOS compatibility remain **[Unverified]** until ADB / on-device testing (Q6, Q14).
