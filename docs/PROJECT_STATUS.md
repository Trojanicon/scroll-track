# SCROLL TRACK project status

## Completed phases

1. Phase 1, requirements and feasibility: documented in the project chat. Decisions: minSdk 29, Google Play distribution target, scroll collector isolated behind an interface so a Play build can ship without it if the accessibility declaration is rejected.
2. Phase 2, project foundation: built and verified running on the Infinix Hot 60i. Gradle with version catalog, Hilt, Navigation Compose, package layout, SCROLL TRACK Charcoal design tokens, five top level destinations that are honest placeholders.

## Phase 3 device findings (Infinix Hot 60i)

1. The accessibility listener connected and produced usable measurements: 1192 events, 92 percent coverage, nearly all from the app reported change.
2. Instagram, Facebook, YouTube, WhatsApp and the launcher produced good data. Chrome produced very few events (14), pending a controlled test. PUBG produced events with no measurements.
3. The reported density is 262.9 dpi, about 1 percent above the value implied by the panel size, so the default calibration factor stays at 1.00.
4. Home screen, system UI and the search box are now excluded from tracking.

## Phase 4 device result

Built and run on the Infinix Hot 60i. Usage access granted and the screen time card works.

## In progress

Phase 5, local data layer. Code written, not yet verified on a device.

1. Room database scrolltrack.db, version 1, schema exported to app/schemas. Tables: daily_app_stats (per day and app: foreground time, openings, scroll pixels, measured and unmeasured event counts) and day_coverage (whether usage was measured for the day, and how long the scroll listener ran).
2. Scroll distance is stored as pixels and converted to meters when read, so a later calibration change applies to history.
3. DataStore holds calibration factor, retention days (default 365), last sync day, and the time history was last cleared.
4. Usage sync runs when the app opens and every 6 hours through WorkManager, covering up to the last 7 days that Android still has events for.
5. Scroll data is held in memory and written every 30 seconds and when the listener stops, so a crash can lose up to 30 seconds.
6. Clear history deletes both tables and stops older Android usage events from being imported again.
7. No destructive migrations: any schema change needs an explicit migration and a migration test.

Previous in progress item for Phase 4 follows.


Phase 4, usage statistics. Code written, not yet verified on a device. Adds UsageStatsManager based screen time and app opening counts for today, shown on the Tracking diagnostics screen.

Definitions:
1. A foreground segment runs from an activity resume until its pause or stop, or until the screen turns off, the keyguard appears, or the device shuts down.
2. Screen time is the sum of foreground segments of tracked apps.
3. An opening is a segment that starts when the app was not already in the foreground. Returning to the same app within 5 seconds with no other app in between continues the same opening.
4. Switching screens inside one app is one opening.
5. Sessions that began before midnight are clipped to the day and do not count as an opening for that day.
6. Raw events are only retained by Android for a few days, so Phase 5 must store daily aggregates.

Previous in progress item follows.


Phase 3, tracking prototype. Code written, not yet verified on a device. Contains an AccessibilityService that listens only to scroll events, a pure Kotlin event processor with unit tests, an in memory diagnostics aggregator, and a Tracking diagnostics screen reached from the Settings tab. No data is persisted.

Measurement rules in the processor:
1. A reported scroll change is used when the event carries one.
2. Otherwise the difference from the previous position of the same view within 2 seconds is used.
3. Anything else is counted as unmeasured and reduces the displayed coverage.
4. Single changes larger than three times the longest screen side are excluded and counted separately.

Phase 3 acceptance questions to answer on the device: which apps emit usable events, what coverage each reaches, how close the estimate is to a known physical scroll distance, and what the reported screen density error is.

## Dependency baseline

AGP 8.13.2, Gradle 8.13, Kotlin 2.2.20, KSP 2.2.20-2.0.3, Hilt 2.57.2, Compose BOM 2026.03.01, Navigation 2.9.8, Lifecycle 2.10.0, Activity Compose 1.13.0, Core KTX 1.18.0, compileSdk 36, targetSdk 36, minSdk 29.

Hilt 2.59 and later require AGP 9 and Gradle 9.1, so Hilt is held at 2.57.2 while the project stays on AGP 8.13.2. Upgrade AGP, Gradle and Hilt together.

## Design decisions not specified in the brief

1. surfaceElevated is #3B4048.
2. outline is #7A8294, chosen to reach 3:1 against background and surface.
3. success is #98C379, warning is #E5C07B, error is #F08A93 (lightened so it reaches 4.5:1 on surface).
4. onPrimary, onSecondary and onTertiary are the background color #282C34.
5. The placeholder screens state which phase builds them and display no data.
6. allowBackup is false until a backup policy is decided.
7. The launcher icon is the system default until Phase 11.

## Known limitations

1. The specified disabled color #5C6370 has a contrast ratio of about 1.95:1 against surface and 2.32:1 against background. That is acceptable for disabled controls but fails the 4.5:1 guideline for placeholder text. Needs a design decision.
2. The secondary accent #C678DD on surface is about 4.0:1. Use it for badges, toggles and large elements, not small body text.
3. System bar icon styling is fixed to the dark style. Phase 7 must make it follow the selected theme when light themes are added.
4. The Phase 3 code has not been compiled by the author. Verify by building and running on a device.
5. The navigation bar label for Achievements wrapped onto two lines in the Phase 2 build. Phase 3 shrinks the label style and limits it to one line.

## Remaining

Phases 3 to 12 as defined in the master prompt.
