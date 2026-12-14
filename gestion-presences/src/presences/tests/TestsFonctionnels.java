package presences.tests;

import presences.AppException;
import presences.data.Depot;
import presences.model.*;
import presences.service.*;
import presences.service.AppelService.CoursVue;

import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/**
 * Tests sans bibliothèque externe (compatibles avec un simple « java »).
 * Usage : java -cp out presences.tests.TestsFonctionnels [dossier-de-sortie-pour-l'exemple-de-fiche]
 */
public class TestsFonctionnels {
    private static int ok = 0, ko = 0;

    private static void verifier(String nom, boolean condition) {
        if (condition) ok++; else ko++;
        System.out.println((condition ? "  [OK] " : "  [ÉCHEC] ") + nom);
    }

    private static boolean refuse(Runnable r) {
        try { r.run(); return false; } catch (AppException e) { return true; }
    }

    public static void main(String[] args) throws Exception {
        Path dossier = Files.createTempDirectory("presences-test");
        Path fichier = dossier.resolve("test.dat");
        Depot depot = new Depot(fichier);
        depot.initialiser();
        AuthService auth = new AuthService(depot);
        GestionService gs = new GestionService(depot);
        AppelService appel = new AppelService(depot);
        ExportService export = new ExportService();

        System.out.println("Authentification");
        Utilisateur admin = auth.connecter("admin", "admin123");
        Enseignant kouame = (Enseignant) auth.connecter("kouame", "prof123");
        Enseignant traore = (Enseignant) auth.connecter("TRAORE", "prof123");
        verifier("l'administrateur se connecte avec le bon profil", admin.getRole() == Role.ADMINISTRATEUR);
        verifier("l'enseignant se connecte avec le bon profil", kouame.getRole() == Role.ENSEIGNANT);
        verifier("mauvais mot de passe refusé", refuse(() -> auth.connecter("kouame", "faux")));
        verifier("identifiant inconnu refusé", refuse(() -> auth.connecter("inconnu", "x")));
        verifier("champs vides refusés", refuse(() -> auth.connecter("", "")));

        System.out.println("Règles de gestion (administrateur)");
        Classe l3 = gs.classes().stream().filter(c -> c.getNom().equals("L3 DASI")).findFirst().orElseThrow();
        Classe l2 = gs.classes().stream().filter(c -> c.getNom().startsWith("L2")).findFirst().orElseThrow();
        Matiere java = gs.matieres().stream().filter(m -> m.getLibelle().equals("Java")).findFirst().orElseThrow();
        verifier("classe en double refusée", refuse(() -> gs.ajouterClasse("l3 dasi")));
        verifier("matricule en double refusé", refuse(() -> gs.ajouterEtudiant("DASI-001", "X", "Y", l3.getId())));
        verifier("login en double refusé", refuse(() -> gs.ajouterEnseignant("A", "B", "kouame", "abcd")));
        Etudiant nouveau = gs.ajouterEtudiant("DASI-099", "Test", "Eleve", l2.getId());
        gs.affecterEtudiantAClasse(nouveau.getId(), l3.getId());
        verifier("un étudiant n'est que dans une classe (la nouvelle remplace l'ancienne)", gs.etudiant(nouveau.getId()).getClasseId() == l3.getId());
        gs.affecter(l3.getId(), java.getId(), traore.getId());
        long nb = gs.affectations().stream().filter(a -> a.getClasseId() == l3.getId() && a.getMatiereId() == java.getId()).count();
        verifier("un seul enseignant par (classe, matière) : l'affectation est remplacée, pas dupliquée", nb == 1);
        gs.affecter(l3.getId(), java.getId(), kouame.getId());   // remise dans l'état initial
        verifier("classe non vide non supprimable", refuse(() -> gs.supprimerClasse(l3.getId())));
        verifier("enseignant désigné non supprimable", refuse(() -> gs.supprimerEnseignant(kouame.getId())));

        System.out.println("Appel (enseignant)");
        List<CoursVue> cours = appel.mesCours(kouame.getId());
        CoursVue coursJava = cours.stream().filter(c -> c.classeNom().equals("L3 DASI") && c.matiereLibelle().equals("Java")).findFirst().orElseThrow();
        verifier("l'enseignant ne voit que ses cours", cours.stream().noneMatch(c -> c.classeNom().equals("L3 DASI") && c.matiereLibelle().equals("UML")));
        verifier("l'enseignant ne peut pas faire l'appel d'un cours qui n'est pas le sien",
                refuse(() -> appel.enregistrerAppel(traore.getId(), coursJava.affectationId(), Set.of())));
        List<Etudiant> liste = appel.etudiantsDuCours(kouame.getId(), coursJava.affectationId());
        Set<Integer> presents = new HashSet<>();
        for (int i = 0; i < liste.size(); i += 2) presents.add(liste.get(i).getId());
        FichePresence f1 = appel.enregistrerAppel(kouame.getId(), coursJava.affectationId(), presents);
        verifier("les étudiants non cochés sont absents", f1.getNbPresents() == presents.size() && f1.getNbAbsents() == liste.size() - presents.size());
        verifier("la fiche contient date, enseignant, classe, matière", f1.getDateHeure() != null && f1.getEnseignantNom().contains("Kouamé")
                && f1.getClasseNom().equals("L3 DASI") && f1.getMatiereLibelle().equals("Java"));
        FichePresence f2 = appel.enregistrerAppel(kouame.getId(), coursJava.affectationId(), Set.of());
        verifier("plusieurs appels le même jour pour la même classe et la même matière", f1.getId() != f2.getId() && appel.historique(kouame.getId()).size() == 2);

        System.out.println("Conservation des fiches validées");
        Etudiant premier = liste.get(0);
        gs.modifierEtudiant(premier.getId(), "DASI-X", "NomModifié", "PrénomModifié", l2.getId());
        gs.supprimerEtudiant(liste.get(1).getId());
        gs.modifierClasse(l3.getId(), "L3 renommée");
        FichePresence relue = appel.fiche(kouame.getId(), f1.getId());
        verifier("la fiche garde les anciennes identités et statuts après modification/suppression d'étudiants",
                relue.getLignes().equals(f1.getLignes()) && relue.getLignes().size() == liste.size());
        verifier("la fiche garde l'ancien nom de classe", relue.getClasseNom().equals("L3 DASI"));
        verifier("un enseignant ne peut pas lire la fiche d'un autre", refuse(() -> appel.fiche(traore.getId(), f1.getId())));
        gs.modifierClasse(l3.getId(), "L3 DASI");

        System.out.println("Persistance");
        Depot depot2 = new Depot(fichier);
        depot2.initialiser();
        verifier("les fiches sont retrouvées après relecture du fichier", new AppelService(depot2).historique(kouame.getId()).size() == 2);
        verifier("le mot de passe n'est pas stocké en clair", !new String(Files.readAllBytes(fichier), "ISO-8859-1").contains("prof123"));

        System.out.println("Exports");
        Path xlsx = dossier.resolve("fiche.xlsx"), pdf = dossier.resolve("fiche.pdf");
        export.exporterExcel(f1, xlsx);
        export.exporterPdf(f1, pdf);
        try (ZipFile z = new ZipFile(xlsx.toFile())) {
            verifier("le fichier Excel est une archive valide avec la feuille", z.getEntry("xl/worksheets/sheet1.xml") != null);
        }
        verifier("le fichier PDF commence par %PDF et finit par %%EOF", new String(Files.readAllBytes(pdf), "ISO-8859-1").startsWith("%PDF-1.4")
                && new String(Files.readAllBytes(pdf), "ISO-8859-1").trim().endsWith("%%EOF"));
        if (args.length > 0) {
            Path sortie = Path.of(args[0]);
            Files.createDirectories(sortie);
            export.exporterExcel(f1, sortie.resolve("exemple_fiche_presence.xlsx"));
            export.exporterPdf(f1, sortie.resolve("exemple_fiche_presence.pdf"));
            System.out.println("  Exemples écrits dans " + sortie.toAbsolutePath());
        }
        System.out.println("\nRésultat : " + ok + " réussis, " + ko + " échec(s).");
        System.exit(ko == 0 ? 0 : 1);
    }
}
