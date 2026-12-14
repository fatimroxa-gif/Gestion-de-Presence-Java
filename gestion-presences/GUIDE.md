# Guide d'installation et d'utilisation — Gestion des présences

## 1. Prérequis
- **Java 17 ou plus récent** (JDK pour compiler, JRE suffisant pour lancer). Vérifier : `java -version`.
- Aucune autre bibliothèque, aucun serveur de base de données.

## 2. Installation et lancement
Le fichier `presences.jar` est fourni, prêt à l'emploi.

| Système | Lancement |
|---|---|
| Windows | double-clic sur `lancer.bat` (ou `java -jar presences.jar`) |
| Linux / macOS | `./lancer.sh` (ou `java -jar presences.jar`) |

Lancez toujours depuis le dossier du projet : les données sont lues et écrites dans `donnees/presences.dat`.

**Recompiler** (facultatif) : avec un JDK 17+, `./build.sh` (Linux/macOS, ou Git Bash sous Windows). Avec un IDE (IntelliJ, Eclipse, NetBeans) : créer un projet Java et ajouter le dossier `src` comme dossier de sources ; la classe de démarrage est `presences.Main`.

**Lancer les tests** (après `./build.sh`) : `./tester.sh` (24 vérifications automatiques).

## 3. Comptes du jeu de données de test
| Profil | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Enseignant (Kouamé Yao) | `kouame` | `prof123` |
| Enseignant (Traoré Awa) | `traore` | `prof123` |

Jeu de données : 2 classes (L3 DASI : 8 étudiants, L2 Informatique : 6 étudiants), 4 matières, 5 cours attribués.
Pour repartir de zéro, supprimez `donnees/presences.dat` : il sera recréé au prochain lancement.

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
