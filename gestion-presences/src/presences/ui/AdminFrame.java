package presences.ui;

import presences.data.Depot;
import presences.model.Utilisateur;
import presences.service.GestionService;

import javax.swing.*;
import java.awt.*;

/** Espace de l'administrateur : un onglet par référentiel. */
public class AdminFrame extends JFrame {
    public AdminFrame(Depot depot, Utilisateur admin) {
        super("UJSL — Gestion des présences — Administration (" + admin.getNomComplet() + ")");
        Ui.appliquerLogoFenetre(this);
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
        JPanel contenu = new JPanel(new BorderLayout(0, 0));
        contenu.setBackground(Ui.FOND);
        contenu.add(Ui.entete("Espace administration", "Bonjour " + admin.getNomComplet() + " — gérez les classes, les étudiants et les cours", deconnexion), BorderLayout.NORTH);
        contenu.add(onglets, BorderLayout.CENTER);
        setContentPane(contenu);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
    }
}
