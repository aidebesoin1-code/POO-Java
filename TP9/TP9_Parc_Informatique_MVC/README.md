# TP9 - Parc informatique (version MVC)

Refonte de la version monolithique (tout dans `GestionEquipementsFrame`) en architecture
**Modele / Vue / Controleur** avec couches *service* et *repository*.

## Lancer

Prerequis : JDK 11 ou plus.

| Action | Linux / macOS | Windows |
|---|---|---|
| Compiler | `./compile.sh` | `compile.bat` |
| Lancer l'application | `./run.sh` | `run.bat` |
| Lancer les tests | `./tests.sh` | - |

Le fichier de donnees est `data/equipements.csv` (cree automatiquement s'il n'existe pas).
On peut aussi passer un autre chemin : `./run.sh autre.csv`.
Dans IntelliJ / Eclipse / VS Code : marquer `src` comme dossier de sources, lancer `parc.Main`
avec comme repertoire de travail la racine du projet.

## Architecture

```
src/parc/
  Main.java                              assemble les couches
  model/        Equipement, StatutEquipement, StatistiquesParc      (donnees)
  repository/   EquipementRepository (interface), CsvEquipementRepository, StockageException
  service/      EquipementService (validation + regles + CRUD), SaisieEquipement, ValidationException
  view/         GestionEquipementsFrame     (Swing uniquement, aucune logique metier)
  controller/   EquipementController        (evenements vue -> service)
tests/parc/TestsParc.java                   31 tests sans dependance externe
```

Flux : `Vue --evenement--> Controleur --> Service --> Repository (CSV)`, puis le controleur
redemande la liste au service et la donne a la vue.

## Corrections par rapport a la version initiale

* **Separation des responsabilites** : la validation, la collection, le CSV et l'UI n'etaient plus melanges.
* **Fichier illisible** : avant, une erreur de chargement laissait une liste vide, et le premier ajout
  *ecrasait* le fichier d'origine. Maintenant les boutons Ajouter / Modifier / Supprimer sont desactives.
* **Messages d'erreur** : "Modifier/Supprimer" sans selection affichait "Prix ou identifiant numerique
  invalide" ; il affiche maintenant "Selectionnez un equipement dans le tableau.".
* **Prix** : accepte `8500,50` (virgule) ; refuse `NaN`, `1e5`, `0x10`, plus de 2 decimales.
* **Champs texte** : le retour chariot `\r` est aussi refuse (il corrompait le CSV).
* **CSV** : detection des identifiants en double, lecture des fichiers Excel (BOM UTF-8, fins de ligne CRLF),
  le message d'erreur indique le numero de ligne fautive.
* **Grille du formulaire** : 18 composants dans une grille 4x4 (colonnes decalees) -> grille 5x4 propre.
* **Tableau** : tri par colonne, prix affiche en `8500.00` (et non `8,500`), selection lue depuis le modele
  metier et non depuis le texte du tableau.
* **Equipement** immuable (plus de setters), `equals/hashCode` sur l'id.
* Annulation (rollback) en memoire si l'ecriture du fichier echoue (conserve de la version initiale).
