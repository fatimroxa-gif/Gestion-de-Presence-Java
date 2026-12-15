package presences.data;

import presences.AppException;
import presences.model.*;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Stockage SQLite. Les anciens fichiers Java serialises sont importes une seule fois. */
public class Depot {
    private final Path fichier;
    private final Path ancienFichier;
    private Base base;

    public Depot(Path fichier) {
        this(fichier, fichier.resolveSibling("presences.dat"));
    }

    public Depot(Path fichier, Path ancienFichier) {
        this.fichier = fichier;
        this.ancienFichier = ancienFichier;
    }

    public Base base() { return base; }

    /** Cree le schema, charge la base SQL ou migre les donnees de demonstration/legacy. */
    public void initialiser() {
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            if (dossier != null) Files.createDirectories(dossier);
            creerSchema();
            if (contientDonnees()) {
                base = chargerSqlite();
            } else if (Files.exists(ancienFichier) && !ancienFichier.equals(fichier)) {
                base = chargerAncienFichier();
                sauver();
            } else {
                base = new Base();
                DonneesDemo.remplir(base);
                sauver();
            }
        } catch (IOException | SQLException e) {
            throw new AppException("Initialisation de la base SQLite impossible : " + fichier, e);
        }
    }

    private Connection connexion() throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + fichier.toAbsolutePath());
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("PRAGMA busy_timeout = 5000");
        }
        return c;
    }

    private void creerSchema() throws SQLException {
        try (Connection c = connexion(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS utilisateurs (
                    id INTEGER PRIMARY KEY,
                    role TEXT NOT NULL CHECK (role IN ('ADMINISTRATEUR', 'ENSEIGNANT')),
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    login TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    sel TEXT NOT NULL,
                    empreinte TEXT NOT NULL
                )
                """);
            s.executeUpdate("CREATE TABLE IF NOT EXISTS classes (id INTEGER PRIMARY KEY, nom TEXT NOT NULL COLLATE NOCASE UNIQUE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS matieres (id INTEGER PRIMARY KEY, libelle TEXT NOT NULL COLLATE NOCASE UNIQUE)");
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS etudiants (
                    id INTEGER PRIMARY KEY,
                    matricule TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    classe_id INTEGER,
                    FOREIGN KEY (classe_id) REFERENCES classes(id)
                )
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS affectations (
                    id INTEGER PRIMARY KEY,
                    classe_id INTEGER NOT NULL,
                    matiere_id INTEGER NOT NULL,
                    enseignant_id INTEGER,
                    UNIQUE (classe_id, matiere_id),
                    FOREIGN KEY (classe_id) REFERENCES classes(id),
                    FOREIGN KEY (matiere_id) REFERENCES matieres(id),
                    FOREIGN KEY (enseignant_id) REFERENCES utilisateurs(id)
                )
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS fiches (
                    id INTEGER PRIMARY KEY,
                    date_heure TEXT NOT NULL,
                    enseignant_id INTEGER NOT NULL,
                    enseignant_nom TEXT NOT NULL,
                    classe_nom TEXT NOT NULL,
                    matiere_libelle TEXT NOT NULL
                )
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS lignes_presence (
                    fiche_id INTEGER NOT NULL,
                    position INTEGER NOT NULL,
                    matricule TEXT NOT NULL,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    present INTEGER NOT NULL CHECK (present IN (0, 1)),
                    PRIMARY KEY (fiche_id, position),
                    FOREIGN KEY (fiche_id) REFERENCES fiches(id) ON DELETE CASCADE
                )
                """);
            s.execute("PRAGMA user_version = 1");
        }
    }

    private boolean contientDonnees() throws SQLException {
        String sql = "SELECT EXISTS(SELECT 1 FROM utilisateurs) OR EXISTS(SELECT 1 FROM classes) "
                + "OR EXISTS(SELECT 1 FROM matieres) OR EXISTS(SELECT 1 FROM etudiants) "
                + "OR EXISTS(SELECT 1 FROM affectations) OR EXISTS(SELECT 1 FROM fiches)";
        try (Connection c = connexion(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            return r.next() && r.getInt(1) != 0;
        }
    }

    private Base chargerSqlite() {
        Base resultat = new Base();
        int maxId = 0;
        try (Connection c = connexion()) {
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                    "SELECT id, role, nom, prenom, login, sel, empreinte FROM utilisateurs ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    String role = r.getString("role");
                    if (Role.ADMINISTRATEUR.name().equals(role)) {
                        resultat.utilisateurs.add(new Administrateur(id, r.getString("nom"), r.getString("prenom"),
                                r.getString("login"), r.getString("sel"), r.getString("empreinte")));
                    } else if (Role.ENSEIGNANT.name().equals(role)) {
                        resultat.utilisateurs.add(new Enseignant(id, r.getString("nom"), r.getString("prenom"),
                                r.getString("login"), r.getString("sel"), r.getString("empreinte")));
                    } else {
                        throw new AppException("Role inconnu dans la base SQLite : " + role);
                    }
                    maxId = Math.max(maxId, id);
                }
            }
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT id, nom FROM classes ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    resultat.classes.add(new Classe(id, r.getString("nom")));
                    maxId = Math.max(maxId, id);
                }
            }
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT id, libelle FROM matieres ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    resultat.matieres.add(new Matiere(id, r.getString("libelle")));
                    maxId = Math.max(maxId, id);
                }
            }
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                    "SELECT id, matricule, nom, prenom, classe_id FROM etudiants ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    Integer classeId = entierNullable(r, "classe_id");
                    resultat.etudiants.add(new Etudiant(id, r.getString("matricule"), r.getString("nom"),
                            r.getString("prenom"), classeId));
                    maxId = Math.max(maxId, id);
                }
            }
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                    "SELECT id, classe_id, matiere_id, enseignant_id FROM affectations ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    Integer enseignantId = entierNullable(r, "enseignant_id");
                    resultat.affectations.add(new Affectation(id, r.getInt("classe_id"),
                            r.getInt("matiere_id"), enseignantId));
                    maxId = Math.max(maxId, id);
                }
            }
            Map<Integer, List<LignePresence>> lignes = new HashMap<>();
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                    "SELECT fiche_id, matricule, nom, prenom, present FROM lignes_presence ORDER BY fiche_id, position")) {
                while (r.next()) {
                    lignes.computeIfAbsent(r.getInt("fiche_id"), k -> new ArrayList<>()).add(
                            new LignePresence(r.getString("matricule"), r.getString("nom"),
                                    r.getString("prenom"), r.getInt("present") != 0));
                }
            }
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                    "SELECT id, date_heure, enseignant_id, enseignant_nom, classe_nom, matiere_libelle FROM fiches ORDER BY id")) {
                while (r.next()) {
                    int id = r.getInt("id");
                    resultat.fiches.add(new FichePresence(id, LocalDateTime.parse(r.getString("date_heure")),
                            r.getInt("enseignant_id"), r.getString("enseignant_nom"), r.getString("classe_nom"),
                            r.getString("matiere_libelle"), lignes.getOrDefault(id, List.of())));
                    maxId = Math.max(maxId, id);
                }
            }
            resultat.recalerProchainId(maxId + 1);
            return resultat;
        } catch (SQLException e) {
            throw new AppException("Lecture de la base SQLite impossible : " + fichier, e);
        }
    }

    /** Remplace les tables par un instantane complet, dans une transaction atomique. */
    public synchronized void sauver() {
        if (base == null) throw new AppException("La base n'a pas encore ete initialisee.");
        try (Connection c = connexion()) {
            c.setAutoCommit(false);
            try {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("DELETE FROM lignes_presence");
                    s.executeUpdate("DELETE FROM fiches");
                    s.executeUpdate("DELETE FROM affectations");
                    s.executeUpdate("DELETE FROM etudiants");
                    s.executeUpdate("DELETE FROM matieres");
                    s.executeUpdate("DELETE FROM classes");
                    s.executeUpdate("DELETE FROM utilisateurs");
                }
                enregistrerUtilisateurs(c);
                enregistrerClasses(c);
                enregistrerMatieres(c);
                enregistrerEtudiants(c);
                enregistrerAffectations(c);
                enregistrerFiches(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Enregistrement SQLite impossible : " + fichier, e);
        }
    }

    private void enregistrerUtilisateurs(Connection c) throws SQLException {
        String sql = "INSERT INTO utilisateurs(id, role, nom, prenom, login, sel, empreinte) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Utilisateur u : base.utilisateurs) {
                p.setInt(1, u.getId()); p.setString(2, u.getRole().name()); p.setString(3, u.getNom());
                p.setString(4, u.getPrenom()); p.setString(5, u.getLogin()); p.setString(6, u.getSel());
                p.setString(7, u.getEmpreinte()); p.addBatch();
            }
            p.executeBatch();
        }
    }

    private void enregistrerClasses(Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO classes(id, nom) VALUES (?, ?)")) {
            for (Classe x : base.classes) { p.setInt(1, x.getId()); p.setString(2, x.getNom()); p.addBatch(); }
            p.executeBatch();
        }
    }

    private void enregistrerMatieres(Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO matieres(id, libelle) VALUES (?, ?)")) {
            for (Matiere x : base.matieres) { p.setInt(1, x.getId()); p.setString(2, x.getLibelle()); p.addBatch(); }
            p.executeBatch();
        }
    }

    private void enregistrerEtudiants(Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO etudiants(id, matricule, nom, prenom, classe_id) VALUES (?, ?, ?, ?, ?)")) {
            for (Etudiant e : base.etudiants) {
                p.setInt(1, e.getId()); p.setString(2, e.getMatricule()); p.setString(3, e.getNom());
                p.setString(4, e.getPrenom());
                if (e.getClasseId() == null) p.setNull(5, java.sql.Types.INTEGER); else p.setInt(5, e.getClasseId());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private void enregistrerAffectations(Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO affectations(id, classe_id, matiere_id, enseignant_id) VALUES (?, ?, ?, ?)")) {
            for (Affectation a : base.affectations) {
                p.setInt(1, a.getId()); p.setInt(2, a.getClasseId()); p.setInt(3, a.getMatiereId());
                if (a.getEnseignantId() == null) p.setNull(4, java.sql.Types.INTEGER); else p.setInt(4, a.getEnseignantId());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private void enregistrerFiches(Connection c) throws SQLException {
        String ficheSql = "INSERT INTO fiches(id, date_heure, enseignant_id, enseignant_nom, classe_nom, matiere_libelle) VALUES (?, ?, ?, ?, ?, ?)";
        String ligneSql = "INSERT INTO lignes_presence(fiche_id, position, matricule, nom, prenom, present) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement fiche = c.prepareStatement(ficheSql); PreparedStatement ligne = c.prepareStatement(ligneSql)) {
            for (FichePresence f : base.fiches) {
                fiche.setInt(1, f.getId()); fiche.setString(2, f.getDateHeure().toString());
                fiche.setInt(3, f.getEnseignantId()); fiche.setString(4, f.getEnseignantNom());
                fiche.setString(5, f.getClasseNom()); fiche.setString(6, f.getMatiereLibelle()); fiche.addBatch();
                int position = 0;
                for (LignePresence l : f.getLignes()) {
                    ligne.setInt(1, f.getId()); ligne.setInt(2, position++); ligne.setString(3, l.matricule());
                    ligne.setString(4, l.nom()); ligne.setString(5, l.prenom()); ligne.setInt(6, l.present() ? 1 : 0);
                    ligne.addBatch();
                }
            }
            fiche.executeBatch();
            ligne.executeBatch();
        }
    }

    private Base chargerAncienFichier() {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(ancienFichier)))) {
            return (Base) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new AppException("Import de l'ancien fichier impossible : " + ancienFichier, e);
        }
    }

    private static Integer entierNullable(ResultSet r, String colonne) throws SQLException {
        int valeur = r.getInt(colonne);
        return r.wasNull() ? null : valeur;
    }
}
