# HydroLoop — Flächenheizungs-Schleifenteiler &amp; Verteiler-Abgleicher

**HydroLoop** (`com.northfield.hydroloop`) ist ein Offline-first kommerzielles Android-Engineering-Tool für HLK-Techniker, Flächenheizungs-Installateure und mechanische Planer.

## Hauptmerkmale
- **Interaktiver Schlangen-PEX-Rohr-Canvas**: Live `6"`, `9"` und `12"` Abstandsregler mit automatisch farbaufgeteilten Kreisen, limitiert auf `250–300 ft` für `1/2"` und `5/8"` O2-Sperr-PEX.
- **Hydronik-Platten- &amp; Glykol-Motor**: Berechnet die BTU/hr·ft²-Kapazität über Betonplatten, Dünnschichtestrich und Balkenkonstruktionen, Bodenbelags-R-Werte, erforderliches GPM (`BTU / (500 × ΔT × glykolFaktor)`), Hazen-Williams-Schleifendruckverlust und Verteiler-Durchflussmesser-Abgleichventileumdrehungen.
- **Verteiler-Durchflussmesser-Abgleichregler**: Visuelles Port-für-Port-Abgleichreglerdeck mit Vierteldrehung-Kalibrierungszielen.
- **Glance Home-Widget**: Live-Heizraum-Abgleichtabelle (`Port-Nr. → Ziel-GPM → Ventileumdrehungen`) direkt auf dem Android-Startbildschirm.
- **Sofortiger Zuschnittslisten-Export**: Offline-CSV (formelinjektionsgesichert), Klartext-Verteiler-Zuschnittslistenteilung und Pro gebrandeter PDF-Pumpen- &amp; Schleifenplanexport.
- **HydroLoop Pro**: Mehrgebäude-Projektbibliothek, Glykol-Mischungsvoreinstellungen, Abstands-Kostenvergleichsmatrix, Firebase AI Logic (`gemini-2.5-flash`) Verteiler-/Grundrissfoto-Analysator und optionales mandantenbezogenes Firebase Auth + Firestore-Backup.

## Datenschutzgarantie
| Datenkategorie | Kostenloser Offline-Modus | Optionaler Pro Cloud-Sync / KI |
|---|---|---|
| Zonen- &amp; Verteilerprojekte | Lokal gespeichert in Room + DataStore | Verschlüsseltes benutzerspezifisches Firestore (`hydroloop`) bei Anmeldung |
| Werbung &amp; Tracker | Keine Werbung, keine Werbe-SDKs von Drittanbietern | Keine Werbung, keine Werbe-SDKs von Drittanbietern |
| Berechtigungen | Keine sensiblen Laufzeitberechtigungen | Android Photo Picker (kein Speicherzugriff erforderlich) |

## Aus dem Quellcode bauen
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
