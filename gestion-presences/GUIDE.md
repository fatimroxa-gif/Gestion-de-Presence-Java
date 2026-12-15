# Guide d'installation et d'utilisation — Gestion des présences

## 1. Prérequis
- **Java 17 ou plus récent** (JDK pour compiler et lancer).
- **Maven 3.8 ou plus récent** pour télécharger le pilote JDBC et construire le JAR autonome.
- Un serveur MySQL (ou MariaDB compatible) doit être installé et démarré. Le pilote officiel MySQL Connector/J est téléchargé par Maven.

## 2. Installation et lancement
Construisez d'abord l'application avec `./build.sh` (Windows : `mvn clean package -DskipTests` depuis la racine du dépôt). Le JAR autonome est créé dans `gestion-presences/target/presences.jar`.

| Système | Lancement |
|---|---|
| Windows | double-clic sur `lancer.bat` (après la compilation) |
| Linux / macOS | `./lancer.sh` (après la compilation) |

La base utilisée est `gestion_presences` sur le serveur MySQL local (`localhost:3306`). Dans HeidiSQL, MySQL Workbench ou phpMyAdmin, exécutez `gestion-presences/sql/creer_base.sql` une fois. L'application crée ensuite ses tables au démarrage.

Par défaut, l'application se connecte avec l'utilisateur `root` sans mot de passe. Pour utiliser d'autres paramètres, définissez `PRESENCES_DB_URL`, `PRESENCES_DB_USER` et `PRESENCES_DB_PASSWORD` dans l'environnement avant de lancer Eclipse ou VS Code. Ne mettez jamais votre mot de passe dans GitHub.

Si `donnees/presences.dat` existe et que les tables MySQL sont vides, l'application importe les données historiques. Le fichier `.dat` original n'est pas supprimé ni modifié. En l'absence de fichier historique, les données de démonstration sont créées.

**Recompiler** : `./build.sh` (Linux/macOS ou Git Bash) ou `mvn clean package -DskipTests` depuis la racine. Dans Eclipse, actualiser le projet Maven après l'ajout du `pom.xml`; la classe de démarrage est `presences.Main`.

**Lancer les tests** (après `./build.sh`) : `./tester.sh` (24 vérifications automatiques).

## 3. Comptes du jeu de données de test
| Profil | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Enseignant (Kouamé Yao) | `kouame` | `prof123` |
| Enseignant (Traoré Awa) | `traore` | `prof123` |

Jeu de données : 2 classes (L3 DASI : 8 étudiants, L2 Informatique : 6 étudiants), 4 matières, 5 cours attribués.
Pour repartir de zéro, sauvegardez puis videz/supprimez la base `gestion_presences` dans votre outil MySQL. Au prochain lancement, les tables et données seront recréées.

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

## 7. Voir les tables MySQL
- **HeidiSQL** : connectez-vous à `localhost`, port `3306`, utilisateur `root`, puis ouvrez `gestion_presences`.
- **MySQL Workbench** ou **phpMyAdmin** : utilisez les mêmes paramètres de connexion. Dans VS Code, installez une extension compatible MySQL et ajoutez une connexion au serveur.
- **Eclipse** : utilisez *Database Development > Data Source Explorer* et créez une connexion MySQL avec l'hôte `localhost`, le port `3306`, la base `gestion_presences` et vos identifiants.
- **GitHub** : GitHub contient le code Java et le script SQL de création. La base active reste dans le serveur MySQL de votre ordinateur; GitHub ne peut pas héberger le serveur.
