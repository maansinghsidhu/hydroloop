# Politique de confidentialité — HydroLoop (`com.northfield.hydroloop`)

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Architecture 100 % hors ligne
HydroLoop fonctionne par défaut entièrement hors ligne. Tous les calculs de plancher radiant, schémas de boucles PEX, zones de collecteurs et programmes d'équilibrage sont stockés localement sur votre appareil à l'aide d'Android Room et Preferences DataStore. HydroLoop demande **zéro autorisation sensible à l'exécution** (pas de localisation, de contacts, de microphone ni d'accès étendu au stockage).

## 2. Synchronisation cloud et authentification optionnelles (Pro)
Si vous choisissez de vous connecter avec Google dans les Paramètres pour activer la sauvegarde multi-appareils :
- L'authentification est gérée via Google Credential Manager et Firebase Authentication (locataire Identity Platform `hydroloop-kpk3z`).
- Vos sauvegardes de chantiers hydroniques et vos préférences sont stockées exclusivement dans votre répertoire utilisateur privé sur Cloud Firestore (base de données `hydroloop`) et ne sont jamais partagées avec des tiers ni utilisées à des fins publicitaires.
- Vous pouvez vous déconnecter ou supprimer vos données synchronisées à tout moment depuis les Paramètres.

## 3. Assistant IA optionnel photo vers équilibrage (Pro)
Lorsque vous sélectionnez explicitement la photo d'un collecteur ou d'un plan à l'aide du sélecteur de photos Android pour l'extraction de zones par IA, l'image sélectionnée et le contexte de la consigne sont transmis via TLS à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour générer vos recommandations de zones radiantes.

## 4. Abonnements et paiements
Les abonnements intégrés et les déblocages à vie sont traités en toute sécurité par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke d'informations de carte de crédit ou de compte bancaire.

## 5. Contact
Questions ou demandes de suppression de données : **support@northfieldsoftware.co.uk**
