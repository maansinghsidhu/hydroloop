# Informativa sulla privacy — HydroLoop (`com.northfield.hydroloop`)

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Architettura Offline-First
HydroLoop funziona al 100% offline per impostazione predefinita. Tutti i calcoli del pavimento radiante, i layout dei circuiti PEX, le zone del collettore e le tabelle di bilanciamento sono memorizzati localmente sul tuo dispositivo utilizzando Android Room e Preferences DataStore. HydroLoop richiede **zero permessi di runtime sensibili** (nessuna posizione, contatti, microfono o accesso esteso all'archiviazione).

## 2. Sincronizzazione Cloud opzionale &amp; Autenticazione (Pro)
Se decidi facoltativamente di accedere con Google nelle Impostazioni per abilitare il backup multi-dispositivo:
- L'autenticazione è gestita tramite Google Credential Manager e Firebase Authentication (tenant Identity Platform `hydroloop-kpk3z`).
- I backup dei tuoi lavori idronici e le preferenze sono memorizzati rigorosamente sotto il tuo percorso utente privato in Cloud Firestore (database `hydroloop`) e non vengono mai condivisi con terze parti o utilizzati per scopi pubblicitari.
- Puoi disconnetterti o eliminare i tuoi dati sincronizzati in qualsiasi momento dalle Impostazioni.

## 3. Assistente IA foto-bilanciamento opzionale (Pro)
Quando selezioni esplicitamente la foto di un collettore o di una pianta tramite il selettore foto Android per l'estrazione delle zone tramite IA, l'immagine selezionata e il contesto del prompt vengono trasmessi via TLS a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per generare le raccomandazioni per le zone radianti.

## 4. Abbonamenti &amp; Pagamenti
Gli abbonamenti in-app e gli sblocchi a vita vengono elaborati in modo sicuro da Google Play Billing. Northfield Software LTD non raccoglie né memorizza dati di carte di credito o conti bancari.

## 5. Contatti
Domande o richieste di cancellazione dei dati: **support@northfieldsoftware.co.uk**
