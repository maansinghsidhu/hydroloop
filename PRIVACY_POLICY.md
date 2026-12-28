# Privacy Policy — HydroLoop (`com.northfield.hydroloop`)

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Offline-First Architecture
HydroLoop operates 100% offline by default. All radiant floor calculations, PEX loop layouts, manifold zones, and balancing schedules are stored locally on your device using Android Room and Preferences DataStore. HydroLoop requests **zero sensitive runtime permissions** (no location, contacts, microphone, or broad storage access).

## 2. Optional Cloud Sync & Authentication (Pro)
If you optionally sign in with Google in Settings to enable multi-device backup:
- Authentication is handled via Google Credential Manager and Firebase Authentication (Identity Platform tenant `hydroloop-kpk3z`).
- Your hydronic job backups and preferences are stored strictly under your private user path in Cloud Firestore (`hydroloop` database) and are never shared with third parties or used for advertising.
- You may sign out or delete your synced data at any time from Settings.

## 3. Optional AI Photo-to-Balance Assistant (Pro)
When you explicitly choose a manifold or floorplan photo using the Android Photo Picker for AI zone extraction, the selected image and prompt context are transmitted over TLS to Firebase AI Logic (`gemini-2.5-flash`) solely to generate your radiant zone recommendations.

## 4. Subscriptions & Payments
In-app subscriptions and lifetime unlocks are processed securely by Google Play Billing. Northfield Software LTD does not collect or store credit card or bank account information.

## 5. Contact
Questions or data deletion requests: **support@northfieldsoftware.co.uk**
