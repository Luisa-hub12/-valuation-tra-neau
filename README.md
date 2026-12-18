# 🛷 Le journal du traîneau · mise en pratique (1 h 30 · 35 points)

Dans la nuit du 24 au 25 décembre, chaque traîneau envoie ses livraisons au Pôle Nord. Les elfes de la logistique reçoivent un fichier de **5 000 lignes**, mal ordonné, rempli d'heures locales du monde entier et de quelques dizaines de lignes corrompues.

Ta mission : écrire un programme qui lit ce fichier et produit **le rapport de la nuit**.

**Règles** : **IA autorisée** (chat, agent, autocomplétion). Langage au choix. Documentation autorisée. Un dépôt Git, des commits réguliers.

L'IA écrit vite, pas forcément juste : **c'est toi qui réponds du code rendu**. Tu dois pouvoir expliquer n'importe quelle ligne, et c'est à toi de vérifier qu'elle respecte les règles ci-dessous. Indique dans ton README l'outil utilisé.

---

## Les fichiers

| Fichier | Taille | Usage |
|---|---|---|
| `livraisons-exemple.csv` | 17 lignes | développer et tester : il contient tous les cas piégeux |
| `livraisons.csv` | 5 001 lignes | le vrai fichier de la nuit, pour le rapport final |

## Le format

```
horodatage;code;ville;cadeaux
2026-12-24T23:30:00+01:00;SLD-0042-A;Dijon;12
...
```

- La **première ligne** est un en-tête, à ignorer.
- Les **lignes vides** sont ignorées.
- Chaque ligne contient **4 champs** séparés par `;`. Le fichier est en UTF-8 (`Montréal`, `São Paulo`…).

## Les règles métier

| # | Règle |
|---|---|
| R1 | L'**horodatage** est au format `AAAA-MM-JJTHH:MM:SS` suivi d'un décalage obligatoire (`+01:00`, `-05:00`, `+05:45` ou `Z`). Heures de 00 à 23, jours de 01 à 31. Une date impossible ou un décalage absent rend la ligne invalide. |
| R2 | Le **code traîneau** respecte le format `SLD-` + 4 chiffres + `-` + 1 lettre **majuscule**. Exemple : `SLD-0042-A`. |
| R3 | Le nombre de **cadeaux** est un entier **strictement positif**, écrit uniquement avec des chiffres (`3.5`, `1e2`, `douze` ou un champ vide sont invalides). |
| R4 | La **fenêtre de livraison** va du **24 décembre 18:00 UTC inclus** au **25 décembre 06:00 UTC exclu**. Une livraison valide en dehors de la fenêtre est classée **en avance** ou **en retard**. |
| R5 | Toute ligne qui ne respecte pas R1, R2, R3 ou le format (exactement 4 champs) est une **erreur**, avec son **numéro de ligne** dans le fichier (l'en-tête est la ligne 1, les lignes vides comptent) et **une seule raison** : la première vérification qui échoue, dans l'ordre `format`, `horodatage`, `code`, `cadeaux`. Une ligne en erreur ne fait pas planter le programme. |

## Le rapport attendu

1. **Livraisons de la nuit** : leur nombre, puis les **5 premières** et les **5 dernières** dans l'ordre chronologique **UTC** (numéro de ligne, heure UTC, code, ville, cadeaux). À horodatage égal, l'ordre du fichier est conservé.
2. **Top 10 des villes** : total des cadeaux livrés dans la fenêtre, du plus grand au plus petit. À égalité, ordre alphabétique.
3. **Total** de cadeaux livrés dans la fenêtre.
4. **Hors fenêtre** : nombre de livraisons en avance et en retard, puis les 5 premières dans l'ordre du fichier (numéro de ligne, ville, `avance` ou `retard`).
5. **Erreurs** : nombre d'erreurs par raison, puis les 5 premières dans l'ordre du fichier (numéro de ligne et raison).

Le format d'affichage est libre (console, Markdown, JSON). Vérifie ton programme sur `livraisons-exemple.csv` : 7 livraisons, 74 cadeaux, 3 hors fenêtre, 5 erreurs.

## Contraintes techniques

- **Aucun `throw`, aucun `null` retourné** dans ton code : les erreurs de parsing sont des valeurs (`Result`, `Either`, `Optional`…).
- Le calcul du rapport se fait par **des fonctions pures, sans mutation** des données reçues. Les lectures de fichier et l'affichage restent en bordure du programme.
- Le code traîneau est validé par une **expression régulière**.
- Le programme est **testé**. Les cas limites des règles sont couverts, sur de petites entrées construites dans les tests.

## Déroulé conseillé

| Durée | Étape | Livrable |
|---|---|---|
| 70 min | Code + tests sur `livraisons-exemple.csv`, une règle à la fois, puis passage sur `livraisons.csv` | code, tests, rapport |
| 20 min | Relecture du code généré, README de quelques lignes (lancer le programme et les tests, outil d'IA utilisé) | `README.md` |

## Bonus

**+2 points** : lance un outil de mutation testing (Stryker, PIT, Stryker.NET, mutmut…) et joins le rapport. Score attendu ≥ 80 %.

## À rendre

Le lien de ton dépôt, avec : le code, les tests, `README.md`.

---

## Lancer le projet (Java 25 / Maven)

- **Lancer les tests** :
  ```bash
  mvn test
  ```
- **Lancer le programme** (sur `livraisons.csv` par défaut) :
  ```bash
  mvn compile exec:java
  ```
- **Lancer le mutation testing (PIT)** :
  ```bash
  mvn test-compile org.pitest:pitest-maven:mutationCoverage
  ```

## Outil d'IA utilisé

- **Antigravity** (voir aussi [UtilisationIA.md](UtilisationIA.md)).

## Rapport obtenu sur `livraisons.csv`

```text
=== RAPPORT (livraisons.csv) ===
1. Livraisons : 4073
  5 premières : [Livraison[numeroLigne=106, instantUtc=2026-12-24T18:00:00Z, code=SLD-1275-L, ville=Mexico, cadeaux=20], Livraison[numeroLigne=261, instantUtc=2026-12-24T18:00:00Z, code=SLD-8370-R, ville=Denver, cadeaux=33], Livraison[numeroLigne=561, instantUtc=2026-12-24T18:00:00Z, code=SLD-8415-Q, ville=Séoul, cadeaux=14], Livraison[numeroLigne=594, instantUtc=2026-12-24T18:00:00Z, code=SLD-1729-Q, ville=Sydney, cadeaux=1], Livraison[numeroLigne=800, instantUtc=2026-12-24T18:00:00Z, code=SLD-5653-F, ville=Dijon, cadeaux=8]]
  5 dernières : [Livraison[numeroLigne=1646, instantUtc=2026-12-25T05:59:59Z, code=SLD-1729-Q, ville=Londres, cadeaux=43], Livraison[numeroLigne=2719, instantUtc=2026-12-25T05:59:59Z, code=SLD-0009-G, ville=Dijon, cadeaux=9], Livraison[numeroLigne=2743, instantUtc=2026-12-25T05:59:59Z, code=SLD-2178-V, ville=Rome, cadeaux=3], Livraison[numeroLigne=3474, instantUtc=2026-12-25T05:59:59Z, code=SLD-2169-D, ville=Lisbonne, cadeaux=39], Livraison[numeroLigne=4636, instantUtc=2026-12-25T05:59:59Z, code=SLD-3256-W, ville=Tokyo, cadeaux=3]]
2. Top 10 villes : [VilleTotal[ville=Paris, totalCadeaux=6754], VilleTotal[ville=Londres, totalCadeaux=5931], VilleTotal[ville=Tokyo, totalCadeaux=5862], VilleTotal[ville=Lyon, totalCadeaux=5509], VilleTotal[ville=New York, totalCadeaux=5418], VilleTotal[ville=Dijon, totalCadeaux=5062], VilleTotal[ville=Pékin, totalCadeaux=4835], VilleTotal[ville=Marseille, totalCadeaux=4621], VilleTotal[ville=Berlin, totalCadeaux=4361], VilleTotal[ville=Los Angeles, totalCadeaux=4155]]
3. Total cadeaux : 123189
4. Hors fenêtre : 360 avance, 517 retard -> [HorsFenetre[numeroLigne=2, ville=Lyon, statut=RETARD], HorsFenetre[numeroLigne=4, ville=Lille, statut=AVANCE], HorsFenetre[numeroLigne=8, ville=Athènes, statut=RETARD], HorsFenetre[numeroLigne=31, ville=Dubaï, statut=AVANCE], HorsFenetre[numeroLigne=35, ville=Marseille, statut=RETARD]]
5. Erreurs (47) : {CODE=14, CADEAUX=13, HORODATAGE=11, FORMAT=9} -> [ErreurLigne[numeroLigne=226, raison=HORODATAGE], ErreurLigne[numeroLigne=238, raison=CADEAUX], ErreurLigne[numeroLigne=271, raison=FORMAT], ErreurLigne[numeroLigne=295, raison=CADEAUX], ErreurLigne[numeroLigne=816, raison=HORODATAGE]]
```

