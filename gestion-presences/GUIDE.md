# Guide d'installation et d'utilisation — Gestion des présences

## 1. Prérequis
- **Java 17 ou plus récent** (JDK pour compiler et lancer).
- **Maven 3.8 ou plus récent** pour télécharger le pilote JDBC et construire le JAR autonome.
- SQLite est embarqué dans l'application via le pilote JDBC : aucun serveur de base de données n'est à démarrer.

## 2. Installation et lancement
Construisez d'abord l'application avec `./build.sh` (Windows : `mvn clean package -DskipTests` depuis la racine du dépôt). Le JAR autonome est créé dans `gestion-presences/target/presences.jar`.

| Système | Lancement |
|---|---|
| Windows | double-clic sur `lancer.bat` (après la compilation) |
| Linux / macOS | `./lancer.sh` (après la compilation) |

La base SQLite est enregistrée dans `gestion-presences/donnees/presences.sqlite`. Les scripts de lancement choisissent ce chemin depuis la racine du dépôt comme depuis le dossier `gestion-presences`.

À la première ouverture après cette mise à jour, si `donnees/presences.dat` existe et qu'aucune donnée SQLite n'existe encore, l'application importe automatiquement les données dans SQLite. Le fichier `.dat` original n'est pas supprimé ni modifié. En l'absence de fichier historique, les données de démonstration sont créées.

**Recompiler** : `./build.sh` (Linux/macOS ou Git Bash) ou `mvn clean package -DskipTests` depuis la racine. Dans Eclipse, actualiser le projet Maven après l'ajout du `pom.xml`; la classe de démarrage est `presences.Main`.

**Lancer les tests** (après `./build.sh`) : `./tester.sh` (24 vérifications automatiques).

## 3. Comptes du jeu de données de test
| Profil | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Enseignant (Kouamé Yao) | `kouame` | `prof123` |
| Enseignant (Traoré Awa) | `traore` | `prof123` |

Jeu de données : 2 classes (L3 DASI : 8 étudiants, L2 Informatique : 6 étudiants), 4 matières, 5 cours attribués.
Pour repartir de zéro, sauvegardez puis supprimez `donnees/presences.sqlite` : la base de démonstration sera recréée au prochain lancement (si l'ancien `.dat` est toujours présent, il sera réimporté).

## 4. Utilisation — Administrateur
Onglets : **Étudiants**, **Classes**, **Matières**, **Enseignants**, **Cours (matières, enseignants)**.
1. Remplissez le formulaire en bas puis **Ajouter** ; cliquez une ligne du tableau pour la modifier ou la supprimer.
2. *Affecter un étudiant à une classe* : onglet Étudiants, choisir la classe puis **Affecter à la classe choisie**.
3. *Définir les matières d'une classe et désigner l'enseignant* : onglet Cours, choisir classe + matière + enseignant puis **Définir la matière et l'enseignant**. Refaire l'opération avec un autre enseignant remplace l'ancien (un seul enseignant par matière et par classe).
4. Une classe, une matière ou un enseignant encore utilisé ne peut pas être supprimé (message explicatif).

## 5. Utilisation — Enseignant
1. **Faire l'appel** : choisir « Classe — Matière » dans la liste (seuls vos cours apparaissent), cocher les étudiants **présents** (les non cochés sont absents), puis **Valider et enregistrer la fiche** et confirmer.
2. **Historique des appels** : liste de vos fiches. **Visualiser la fiche** (ou double-clic) affiche le détail nominatif.
3. **Exporter en PDF / en Excel** : sélectionner une fiche puis choisir l'emplacement du fichier.

Plusieurs appels le même jour pour la même classe et la même matière sont possibles : chacun donne une fiche distincte, horodatée.

## 6. Fichiers fournis
`presences.jar` (application), `src/` (code source), `donnees/` (jeu de données), `exemple/` (fiche exportée PDF et Excel), `docs/` (diagrammes UML en PlantUML).

## 7. Consulter la base SQLite
- Fichier : `gestion-presences/donnees/presences.sqlite` (ou `donnees/presences.sqlite` si le dépôt courant est déjà le dossier `gestion-presences`).
- **VS Code** : ouvrir le dossier du projet, installer l'extension « SQLite » depuis le Marketplace, puis ouvrir le fichier `.sqlite` avec la commande `SQLite: Open Database`.
- **Eclipse** : le fichier apparaît dans Project Explorer après actualisation du projet. Pour parcourir les tables dans l'IDE, utiliser la vue Data Source Explorer avec un profil SQLite et le pilote JDBC Xerial fourni par la dépendance Maven.
- **GitHub** : le fichier est conservé dans la branche `fatim`, mais l'aperçu Web de GitHub ne présente pas les tables d'un fichier binaire. Télécharger le fichier puis l'ouvrir dans VS Code ou Eclipse.
