# HydroLoop (`hydroloop`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #61 of 150 (Wave 3 · Position #1/30)
- **Package ID:** `com.northfield.hydroloop`
- **Google Play Title (`<= 30` chars):** `HydroLoop: Radiant Floor Calc`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **87/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `hydroloop-kpk3z`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `hydroloop`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydroloop`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Radiant floor PEX loop splitter, glycol GPM calculator & manifold balancing deck
- **Competitor Gap Verified:** Existing hydronic apps like HyTools and HVAC Hydronic Pipe Calculator compute generic pipe head loss and Cv/Kv values, but lack an interactive radiant floor tubing loop splitter (300 ft PEX limit), spacing visualizer, and manifold balancing turn-schedule export.
- **Primary ASO Keyword:** `radiant floor heating calculator`
- **Secondary ASO Keywords:** `hydronic manifold balancer`, `pex radiant loop length calculator`, `hydronic pump head calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Bottom-Sheet Inspector Deck**
- **Design Archetype:** Nordic Architectural Heating Grid
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F2` · Dark Surface: `#16191D`
  - Primary Accent: `#D84315` · Secondary Accent: `#2E7D32`
- **Typography Pairing:** DM Sans (Zone Labels) + Space Mono (GPM/Ft/Head Readouts) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive serpentine PEX tubing layout canvas with live spacing controls (6"/9"/12"), automatic max-300ft loop color-splitting, and manifold flow-meter balancing dials.
- **Native Android Superpower:** Glance Home Widget displaying the active manifold balancing table (Port # -> Target GPM -> Valve Turns) for hands-free boiler-room balancing
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline radiant floor hydronic engine calculating floor-slab BTU/hr-ft2 output (covering slab-on-grade, thin-pour, and joist staple-up R-values), automatic loop segmentation capped at 250-300 ft max circuit length for 1/2" & 5/8" O2-barrier PEX, required GPM per loop (GPM = BTU / (500 * deltaT * glycolFactor)), Hazen-Williams loop head loss, and manifold flow-meter balancing turns.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline radiant floor tubing loop splitter, GPM flow rate, and manifold head-loss calculator with zero login or ads
- Interactive serpentine PEX tubing grid canvas with live 6"/9"/12" spacing toggle and max-300ft loop warning
- Single-manifold multi-zone balancing sheet stored locally offline
- Instant CSV & plain-text PEX tubing roll & manifold port cut-list share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`hydroloop_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`hydroloop_pro_yearly`): `$27.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`hydroloop_pro_lifetime`): `$54.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) floor-covering/sketch analyzer and glycol-derating balance advisor
- Multi-device project backup & installer sync via Firebase Auth + Cloud Firestore
- Branded PDF manifold balancing schedule, loop length map, and boiler pump head spec sheet
- Unlimited multi-building job library, propylene/ethylene glycol mix presets, and tubing-spacing cost comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Zone-schedule & manifold photo-to-balance assistant via Firebase AI Logic (gemini-2.5-flash): pick a photo of an existing unmarked mechanical-room manifold or floorplan sketch to auto-populate zone areas, flooring coverings (hardwood/tile/carpet R-values), and suggest delta-T balancing adjustments.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`hydronic_jobs`, `manifold_zones`, `glycol_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-radiant-loop-splitter.yaml`
- `.maestro/02-manifold-gpm-balancer.yaml`
- `.maestro/03-tubing-cutlist-share.yaml`
