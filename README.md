# Carnet de recettes avec photo — Sujet 15

Application Android native (Java) réalisée pour le TP de **Programmation Mobile L3**
(UNIKIN, Faculté des Sciences et Technologies, Mention Mathématiques, Statistique et Informatique).

> **Sujet 15 :** Ingrédients et photo du plat prise avec la caméra.
> **Règle testée :** les quantités sont recalculées selon le nombre de personnes.

<<<<<<< Updated upstream

=======
>>>>>>> Stashed changes
## Fonctionnalités

- **Liste des recettes** : recherche par nom de plat ou par ingrédient, vignette photo,
  suppression avec confirmation, état vide soigné.
- **Formulaire avec validation** : nom du plat, nombre de personnes de base, ingrédients
  dynamiques (nom, quantité, unité), étapes de préparation, photo prise avec la caméra
  (ou choisie dans la galerie).
- **Fiche recette** : photo en en-tête, boutons **− / +** pour changer le nombre de
  personnes, quantités recalculées en direct (la quantité de base reste affichée),
  badge du facteur multiplicateur (`× 2`, `× 0,5`…), modification de la recette.
- **Persistance** : toutes les recettes sont enregistrées dans `SharedPreferences`
  (liste JSON) et les photos dans le dossier privé de l'application ; les données
  restent après la fermeture de l'application.

## Règle du sujet

Pour une recette prévue pour `servings` personnes, la quantité d'un ingrédient pour
`targetServings` personnes vaut :

```
quantité recalculée = quantité de base × targetServings / servings
```

Le résultat est arrondi à 2 décimales (`Recipe.roundQuantity`) et affiché sans zéros
inutiles (`Recipe.formatQuantity`). Un nombre de personnes inférieur à 1 lève une
`IllegalArgumentException`.

## Architecture MVVM

```
app/src/main/java/com/luc1fer/carnet_recettes/
├── models/
│   ├── Ingredient.java                  # modèle ingrédient
│   └── Recipe.java                      # modèle recette + règle de recalcul
├── viewmodels/
│   └── RecipeViewModel.java             # état, recherche, ajout/modif/suppression
├── views/
│   ├── MainActivity.java                # écran 1 : liste + recherche
│   ├── RecipeAdapter.java               # adapter RecyclerView
│   ├── RecipeFormActivity.java          # écran 2 : formulaire validé + photo
│   └── RecipeDetailActivity.java        # écran 3 : fiche + quantités recalculées
├── data/
│   ├── RecipeRepository.java            # contrat de persistance
│   └── SharedPreferencesRecipeRepository.java
├── util/
│   └── PhotoHelper.java                 # caméra, galerie, redimensionnement
└── CarnetApp.java                       # Application, ViewModel partagé
```

- **Models** : `Recipe`, `Ingredient` — aucune dépendance Android.
- **ViewModel** : `RecipeViewModel` — ne dépend pas d'Android, testable avec JUnit ;
  il notifie les vues via `RecipeViewModel.Listener`.
- **Views** : activités + layouts XML ; elles observent le ViewModel et ne contiennent
  pas la règle métier.

## Tests unitaires

```bash
./gradlew testDebugUnitTest
```

9 tests JUnit 4 (rapport : `app/build/reports/tests/testDebugUnitTest/index.html`) :

- `RecipeTest` (6 tests) : règle de recalcul (×2, ÷2, inchangé, arrondi à 2 décimales,
  nombre de personnes invalide, formatage des quantités).
- `RecipeViewModelTest` (3 tests) : persistance via un dépôt en mémoire, recherche par
  nom et par ingrédient, tri par date.

## Captures d'écran

| Liste vide | Liste des recettes | Choix de la photo |
|:---:|:---:|:---:|
| <img src="screenshots/home.jpg" width="240"> | <img src="screenshots/list.jpg" width="240"> | <img src="screenshots/image-method.jpg" width="240"> |

| Formulaire rempli | Fiche recette : quantités recalculées (× 1.5) |
|:---:|:---:|
| <img src="screenshots/fill.jpg" width="300"> | <img src="screenshots/edit.jpg" width="300"> |

- `home.jpg` — état vide de l'écran d'accueil.
- `list.jpg` — liste des recettes avec photo, nombre de personnes et nombre d'ingrédients.
- `image-method.jpg` — choix de la photo : caméra ou galerie.
- `fill.jpg` — formulaire avec photo, ingrédients et unités.
- `edit.jpg` — fiche « Desert » passée de 4 à 6 personnes : `1.5 kg → 2.25 kg` et `1 kg → 1.5 kg` (badge `× 1.5`).

## Lancer le projet

Prérequis : JDK 17, Android SDK (compileSdk 37, minSdk 26).

```bash
# Compiler et installer la version debug sur un appareil/émulateur connecté
./gradlew installDebug

# Lancer les tests unitaires
./gradlew testDebugUnitTest

# Générer l'APK release
./gradlew assembleRelease
# APK généré : app/build/outputs/apk/release/app-release.apk
```

Ou ouvrir le dossier dans Android Studio puis **Run ▶**.

## APK

L'APK release est joint à la page **Releases** du dépôt GitHub
(`app-release.apk`, signé avec la clé de debug pour le TP).

## Remarque sur la technologie

Le TP demandait Flutter ; à la demande explicite du responsable du groupe, cette
version est écrite en **Java natif Android** (même architecture MVVM, mêmes écrans,
même règle, mêmes tests unitaires, mêmes livrables).
