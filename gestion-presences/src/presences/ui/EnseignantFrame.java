package presences.ui;

import presences.data.Depot;
import presences.model.Enseignant;
import presences.service.AppelService;

import javax.swing.*;
import java.awt.*;

/** Espace de l'enseignant : appel et historique. */
public class EnseignantFrame extends JFrame {
    public EnseignantFrame(Depot depot, Enseignant enseignant) {
        super("UJSL — Gestion des présences — Enseignant (" + enseignant.getNomComplet() + ")");
        Ui.appliquerLogoFenetre(this);
        AppelService service = new AppelService(depot);
        PanneauHistorique historique = new PanneauHistorique(enseignant, service);
        PanneauAppel appel = new PanneauAppel(enseignant, service, historique::rafraichir);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Faire l'appel", appel);
        onglets.addTab("Historique des appels", historique);
        onglets.addChangeListener(e -> { if (onglets.getSelectedComponent() == appel) appel.recharger(); else historique.rafraichir(); });

        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(e -> { dispose(); new LoginFrame(depot).setVisible(true); });
        JPanel contenu = new JPanel(new BorderLayout(0, 0));
        contenu.setBackground(Ui.FOND);
        contenu.add(Ui.entete("Espace enseignant", "Bonjour " + enseignant.getNomComplet() + " — appel et historique des présences", deconnexion), BorderLayout.NORTH);
        contenu.add(onglets, BorderLayout.CENTER);
        setContentPane(contenu);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 700);
        setMinimumSize(new Dimension(860, 580));
        setLocationRelativeTo(null);
    }
}
