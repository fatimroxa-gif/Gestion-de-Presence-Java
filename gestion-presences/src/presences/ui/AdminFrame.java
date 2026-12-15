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
        JPanel resume = new JPanel(new GridLayout(1, 3, 12, 0));
        resume.setBackground(Ui.FOND);
        resume.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        resume.add(Ui.carteStat("Étudiants", String.valueOf(gs.etudiants().size()), "inscrits dans l’établissement", Ui.ACCENT));
        resume.add(Ui.carteStat("Classes", String.valueOf(gs.classes().size()), "groupes pédagogiques", new Color(59, 130, 246)));
        resume.add(Ui.carteStat("Enseignants", String.valueOf(gs.enseignants().size()), "comptes actifs", new Color(245, 158, 11)));
        JPanel espace = new JPanel(new BorderLayout(0, 0));
        espace.setBackground(Ui.FOND);
        espace.add(resume, BorderLayout.NORTH);
        espace.add(onglets, BorderLayout.CENTER);
        contenu.add(espace, BorderLayout.CENTER);
        setContentPane(contenu);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
    }
}
