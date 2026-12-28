# HydroLoop — Ripartitore di circuiti a pavimento radiante &amp; Bilanciatore collettore

**HydroLoop** (`com.northfield.hydroloop`) è uno strumento ingegneristico Android commerciale offline-first costruito per tecnici HVAC di impianti idronici, installatori di pavimenti radianti e stimatori meccanici.

## Caratteristiche principali
- **Canvas tubi PEX a serpentina interattivo**: Controlli live del passo `6"`, `9"` e `12"` con circuiti con divisione di colore automatica limitati a `250–300 ft` per PEX con barriera O2 da `1/2"` e `5/8"`.
- **Motore idronico per massetto &amp; glicole**: Calcola la capacità BTU/hr·ft² su massetti a terra, autolivellanti sottili e strutture a travetti, valori R di rivestimento pavimento, GPM richiesti (`BTU / (500 × ΔT × fattoreGlicole)`), perdita di carico del circuito Hazen-Williams e giri della valvola di bilanciamento del flussimetro del collettore.
- **Manopole di bilanciamento flussimetro collettore**: Deck visivo di bilanciamento porta per porta con target di calibrazione a un quarto di giro.
- **Widget Glance per la schermata iniziale**: Tabella di bilanciamento della centrale termica in tempo reale (`Porta N. → GPM target → Giri valvola`) direttamente sulla schermata iniziale di Android.
- **Esportazione immediata della lista di taglio**: CSV offline (protetto da iniezione di formule), condivisione lista di taglio collettore in testo semplice ed esportazione specifica pompa e circuito in PDF brandizzato Pro.
- **HydroLoop Pro**: Libreria di progetti multi-edificio, preset miscela glicole, matrice di confronto costi di spaziatura, analizzatore foto collettore/pianta Firebase AI Logic (`gemini-2.5-flash`) e autenticazione Firebase + backup Firestore tenant opzionale.

## Garanzia sulla privacy
| Categoria di dati | Modalità offline gratuita | Cloud Sync opzionale Pro / IA |
|---|---|---|
| Progetti zone &amp; collettori | Memorizzati localmente in Room + DataStore | Firestore crittografato associato all'utente (`hydroloop`) all'accesso |
| Annunci &amp; Tracker | Zero annunci, zero SDK pubblicitari di terze parti | Zero annunci, zero SDK pubblicitari di terze parti |
| Permessi | Zero permessi di runtime sensibili | Selettore foto Android (nessun permesso di archiviazione richiesto) |

## Compila dal codice sorgente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
