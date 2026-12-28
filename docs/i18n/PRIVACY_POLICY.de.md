# Datenschutzrichtlinie — HydroLoop (`com.northfield.hydroloop`)

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Offline-First-Architektur
HydroLoop arbeitet standardmäßig zu 100% offline. Alle Flächenheizungsberechnungen, PEX-Schleifenlayouts, Verteilerzonen und Abgleichpläne werden lokal auf Ihrem Gerät mithilfe von Android Room und Preferences DataStore gespeichert. HydroLoop fordert **keine sensiblen Laufzeitberechtigungen** an (kein Standort, keine Kontakte, kein Mikrofon oder erweiterter Speicherzugriff).

## 2. Optionaler Cloud-Sync &amp; Authentifizierung (Pro)
Wenn Sie sich in den Einstellungen optional mit Google anmelden, um ein Multi-Device-Backup zu aktivieren:
- Die Authentifizierung erfolgt über Google Credential Manager und Firebase Authentication (Identity-Platform-Mandant `hydroloop-kpk3z`).
- Ihre Hydronik-Projektsicherungen und Einstellungen werden streng unter Ihrem privaten Benutzerpfad in Cloud Firestore (`hydroloop`-Datenbank) gespeichert und niemals an Dritte weitergegeben oder für Werbung verwendet.
- Sie können sich jederzeit abmelden oder Ihre synchronisierten Daten in den Einstellungen löschen.

## 3. Optionaler KI-Foto-Abgleichassistent (Pro)
Wenn Sie explizit ein Verteiler- oder Grundrissfoto über den Android Photo Picker für die KI-Zonenextraktion auswählen, werden das ausgewählte Bild und der Prompt-Kontext über TLS an Firebase AI Logic (`gemini-2.5-flash`) übertragen, ausschließlich um Ihre Heizungszonenempfehlungen zu generieren.

## 4. Abonnements &amp; Zahlungen
In-App-Abonnements und lebenslange Freischaltungen werden sicher über Google Play Billing abgewickelt. Northfield Software LTD sammelt oder speichert keine Kreditkarten- oder Bankkontodaten.

## 5. Kontakt
Fragen oder Anfragen zur Löschung von Daten: **support@northfieldsoftware.co.uk**
