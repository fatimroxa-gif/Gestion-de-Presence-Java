package presences.tests;

import presences.data.Depot;
import presences.model.*;
import presences.service.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Génère un exemple de fiche exportée (PDF + Excel) à partir des données de démonstration. */
public class ExempleFiche {
    public static void main(String[] args) throws Exception {
        Depot depot = new Depot(Files.createTempDirectory("exemple").resolve("e.dat"));
        depot.initialiser();
        Enseignant ens = (Enseignant) new AuthService(depot).connecter("kouame", "prof123");
        AppelService appel = new AppelService(depot);
        AppelService.CoursVue cours = appel.mesCours(ens.getId()).stream().filter(c -> c.matiereLibelle().equals("Java")).findFirst().orElseThrow();
        List<Etudiant> liste = appel.etudiantsDuCours(ens.getId(), cours.affectationId());
        Set<Integer> presents = new HashSet<>();
        for (int i = 0; i < liste.size(); i++) if (i % 3 != 1) presents.add(liste.get(i).getId());
        FichePresence f = appel.enregistrerAppel(ens.getId(), cours.affectationId(), presents);
        Path sortie = Path.of(args.length > 0 ? args[0] : "exemple");
        Files.createDirectories(sortie);
        new ExportService().exporterExcel(f, sortie.resolve("exemple_fiche_presence.xlsx"));
        new ExportService().exporterPdf(f, sortie.resolve("exemple_fiche_presence.pdf"));
    }
}
