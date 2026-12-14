package presences.ui;

import presences.data.Depot;
import presences.model.Utilisateur;
import presences.service.GestionService;

import javax.swing.*;
import java.awt.*;

/** Espace de l'administrateur : un onglet par référentiel. */
public class AdminFrame extends JFrame {
    public AdminFrame(Depot depot, Utilisateur admin) {
        super("Gestion des présences — Administration (" + admin.getNomComplet() + ")");
        GestionService gs = new GestionService(depot);
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Étudiants", new PanneauxAdmin.Etudiants(gs));
        onglets.addTab("Classes", new PanneauxAdmin.Classes(gs));
        onglets.addTab("Matières", new PanneauxAdmin.Matieres(gs));
        onglets.addTab("Enseignants", new PanneauxAdmin.Enseignants(gs));
        onglets.addTab("Cours (matières, enseignants)", new PanneauxAdmin.Affectations(gs));
        onglets.addChangeListener(e -> ((PanneauCrud) onglets.getSelectedComponent()).rafraichir());

        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(e -> { dispose(); new LoginFrame(depot).setVisible(true); });
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        haut.add(deconnexion);

        add(haut, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 640);
        setLocationRelativeTo(null);
    }
}
