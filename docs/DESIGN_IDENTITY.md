# HydroLoop — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype
**Nordic Architectural Heating Grid** — Clean mechanical-engineering drafting sheets paired with radiant-slab thermal schematics and precision boiler-room flow instrumentation.

## 2. Verified WCAG AA Light & Dark Color System (`>= 4.5:1` Contrast)

### Light Theme (Drafting Paper & Copper Terracotta)
- **Background / Surface**: `#FAF7F2` (Warm Architectural Paper)
- **Surface Container Low**: `#F2EDE4`
- **Surface Container High**: `#E7E0D3`
- **Primary**: `#BF360C` (Deep Radiant Copper-Terracotta — `5.64:1` contrast with `#FFFFFF` `onPrimary`, `5.29:1` against `#FAF7F2`)
- **Primary Accent / Canvas Stroke**: `#D84315` (Hot Supply PEX Line)
- **Primary Container**: `#FFDAD0` (`onPrimaryContainer`: `#3E0D00`)
- **Secondary**: `#2E7D32` (Balanced Hydronic Valve Green — `5.13:1` contrast with `#FFFFFF` `onSecondary`)
- **Secondary Container**: `#C8E6C9` (`onSecondaryContainer`: `#0B3010`)
- **Tertiary**: `#1565C0` (Cool Return PEX Line — `5.75:1` contrast with `#FFFFFF`)
- **On Surface**: `#1B1D21` (`15.5:1` against `#FAF7F2`)
- **On Surface Variant**: `#52504B` (`7.3:1` against `#FAF7F2`)
- **Outline / Grid Hairline**: `#C8C0B2`
- **Error**: `#B3261E` (`onError`: `#FFFFFF`)

### Dark Theme (Boiler-Room Slate & Luminous Copper)
- **Background / Surface**: `#16191D` (Slate Boiler-Room Charcoal)
- **Surface Container Low**: `#1E2228`
- **Surface Container High**: `#272C34`
- **Primary**: `#FF8A65` (Luminous Copper — `7.4:1` against `#16191D`, `onPrimary`: `#240B02`)
- **Primary Accent / Canvas Stroke**: `#FF7043`
- **Primary Container**: `#5C1D0C` (`onPrimaryContainer`: `#FFDAD0`)
- **Secondary**: `#66BB6A` (Luminous Balanced Valve Green — `7.5:1` against `#16191D`, `onSecondary`: `#07210B`)
- **Secondary Container**: `#18441D` (`onSecondaryContainer`: `#C8E6C9`)
- **Tertiary**: `#64B5F6` (Cool Return PEX — `7.9:1` against `#16191D`, `onTertiary`: `#041E3A`)
- **On Surface**: `#F3EFE8` (`15.0:1` against `#16191D`)
- **On Surface Variant**: `#B8B3AA` (`8.2:1` against `#16191D`)
- **Outline / Grid Hairline**: `#3D444E`
- **Error**: `#FF8A80` (`onError`: `#2B0807`)

- **Material You Dynamic Color**: Optional toggle in Settings (default `false` so the Nordic Architectural Heating Grid palette defines the signature identity).

## 3. Typography Pairing
- **Display & Zone Labels**: **DM Sans** (`res/font/dm_sans_regular.ttf`, variable weight)
- **Numeric Metrics, GPM, Loop Lengths, Head Loss & Valve Turns**: **Space Mono** (`res/font/space_mono_regular.ttf`, `res/font/space_mono_bold.ttf`) with `fontFeatureSettings = "tnum"` on every numeric readout so live slider/spacing adjustments never jitter horizontally.

## 4. Navigation Architecture & Signature Micro-Interaction
- **Bottom-Sheet Inspector Deck**: Zero multi-tab clone chrome. A single high-craft drafting stage hosts the interactive Compose `Canvas` (toggling between **Serpentine PEX Grid** and **Manifold Balancing Dials**), a live `tnum` hydraulic telemetry strip, and a zone port deck. Tapping any zone or deck action opens a dedicated `ModalBottomSheet` inspector (Zone Geometry & Slab, Cut-List & Export, Project Library & Glycol Matrix, AI Photo-to-Balance, Pro & Cloud Sync).
- **Signature Canvas Interaction**: Live `6"` / `9"` / `12"` spacing chips dynamically redraw serpentine PEX circuits, automatically color-splitting circuits that exceed the 250–300 ft cap and animating flow-meter valve needles with spring physics and `HapticFeedbackType.TextHandleMove`.

## 5. Native Android Superpower & Accessibility
- **Glance Home Widget (`ManifoldGlanceWidget`)**: Displays the active manifold balancing table (`Port # -> Target GPM -> Valve Turns`) plus total BTU/hr and GPM for hands-free boiler-room balancing.
- **App Shortcuts (`shortcuts.xml`)**: Direct launch into Loop Grid, Manifold Dials, and Cut-List Export.
- **Accessibility**: `>= 48.dp` touch targets, `statusBarsPadding()` on top headers, `testTagsAsResourceId = true` on root and every `ModalBottomSheet`/`AlertDialog`, full RTL (`supportsRtl="true"`) & `150%` `fontScale` wrapping resilience.
