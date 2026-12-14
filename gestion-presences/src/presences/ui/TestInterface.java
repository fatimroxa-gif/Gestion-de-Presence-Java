package presences.ui;

import presences.data.Depot;
import presences.model.Enseignant;
import presences.service.AppelService;
import presences.service.GestionService;

import java.nio.file.Files;
import java.nio.file.Path;

/** Test de fumée sans écran : construit tous les panneaux de l'interface sur les données de démonstration. */
public class TestInterface {
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Depot depot = new Depot(Files.createTempDirectory("presences-ui").resolve("ui.dat"));
        depot.initialiser();
        GestionService gs = new GestionService(depot);
        new PanneauxAdmin.Etudiants(gs); new PanneauxAdmin.Classes(gs); new PanneauxAdmin.Matieres(gs);
        new PanneauxAdmin.Enseignants(gs); PanneauxAdmin.Affectations aff = new PanneauxAdmin.Affectations(gs);
        aff.ajouter();   // aucune exception : la première classe et la première matière sont choisies
        Enseignant ens = gs.enseignants().get(0);
        AppelService service = new AppelService(depot);
        PanneauHistorique h = new PanneauHistorique(ens, service);
        PanneauAppel p = new PanneauAppel(ens, service, h::rafraichir);
        p.recharger();
        System.out.println("Interface : tous les panneaux se construisent correctement.");
    }
}
