# HydroLoop — Radiant Floor Loop Splitter & Manifold Balancer

**HydroLoop** (`com.northfield.hydroloop`) is an offline-first commercial Android engineering tool built for hydronic HVAC technicians, radiant-floor installers, and mechanical estimators.

## Key Features
- **Interactive Serpentine PEX Tubing Canvas**: Live `6"`, `9"`, and `12"` spacing controls with automatic color-split circuits capped at `250–300 ft` for `1/2"` and `5/8"` O2-barrier PEX.
- **Hydronic Slab & Glycol Engine**: Computes floor-slab BTU/hr·ft² capacity across slab-on-grade, thin-pour, and joist staple-up constructions, flooring covering R-values, required GPM (`BTU / (500 × ΔT × glycolFactor)`), Hazen-Williams loop head loss, and manifold flow-meter balancing valve turns.
- **Manifold Flow-Meter Balancing Dials**: Visual port-by-port balancing dial deck with quarter-turn calibration targets.
- **Glance Home Widget**: Live boiler-room balancing table (`Port # → Target GPM → Valve Turns`) directly on the Android home screen.
- **Instant Cut-List Export**: Offline CSV (formula-injection hardened), plain-text manifold cut-list sharing, and Pro branded PDF pump & loop schedule export.
- **HydroLoop Pro**: Multi-building job library, glycol mix presets, spacing cost comparison matrix, Firebase AI Logic (`gemini-2.5-flash`) manifold/floorplan photo analyzer, and optional tenant-scoped Firebase Auth + Firestore backup.

## Privacy Guarantee
| Data Category | Free Offline Mode | Optional Pro Cloud Sync / AI |
|---|---|---|
| Zone & Manifold Projects | Stored locally in Room + DataStore | Encrypted user-scoped Firestore (`hydroloop`) when signed in |
| Ads & Trackers | Zero ads, zero third-party ad SDKs | Zero ads, zero third-party ad SDKs |
| Permissions | Zero sensitive runtime permissions | Android Photo Picker (no storage permission needed) |

## Build From Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
