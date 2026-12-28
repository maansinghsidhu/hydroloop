# HydroLoop — Répartiteur de boucles de plancher radiant et équilibreur de collecteur

**HydroLoop** (`com.northfield.hydroloop`) est un outil d'ingénierie commerciale Android fonctionnant 100 % hors ligne, conçu pour les techniciens CVC hydroniques, les installateurs de planchers radiants et les estimateurs mécaniques.

## Fonctionnalités clés
- **Toile interactive de tubes PEX en serpentin** : Commandes en direct pour l'espacement de `6"`, `9"` et `12"` avec circuits divisés par couleur automatiquement limités à `250–300 ft` pour le PEX à barrière d'oxygène de `1/2"` et `5/8"`.
- **Moteur hydronique pour dalles et glycol** : Calcule la capacité du sol en BTU/hr·ft² sur dalle, chape mince et solivages, les valeurs R des revêtements, le GPM requis (`BTU / (500 × ΔT × facteurGlycol)`), la perte de charge Hazen-Williams et les tours de vannes d'équilibrage du collecteur.
- **Cadrans d'équilibrage avec débitmètre sur le collecteur** : Tableau de repérage visuel port par port avec objectifs de réglage au quart de tour.
- **Widget d'écran d'accueil Glance** : Tableau d'équilibrage de chaufferie en direct (`Port n° → GPM cible → Tours de vanne`) directement sur l'écran d'accueil Android.
- **Exportation instantanée de liste de coupe** : CSV hors ligne (protégé contre l'injection de formules), partage de listes de coupe en texte brut et exportation Pro en PDF personnalisé des plannings de pompes et de boucles.
- **HydroLoop Pro** : Bibliothèque de chantiers multi-bâtiments, préréglages de mélanges de glycol, matrice de comparaison des coûts d'espacement, analyseur photo de collecteurs/plans Firebase AI Logic (`gemini-2.5-flash`) et sauvegarde cloud optionnelle Firestore + Firebase Auth liée au locataire.

## Garantie de confidentialité
| Catégorie de données | Mode gratuit hors ligne | Synchronisation cloud et IA Pro optionnelles |
|---|---|---|
| Projets de zones et de collecteurs | Stockés localement dans Room + DataStore | Firestore chiffré et lié à l'utilisateur (`hydroloop`) lors de la connexion |
| Publicités et traceurs | Zéro publicité, zéro SDK publicitaire tiers | Zéro publicité, zéro SDK publicitaire tiers |
| Autorisations | Zéro autorisation sensible à l'exécution | Sélecteur de photos Android (aucun accès au stockage requis) |

## Compiler à partir du code source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
