package presences.ui;

import presences.data.Depot;
import presences.model.Enseignant;
import presences.model.Utilisateur;
import presences.service.AuthService;
import presences.AppException;

import javax.swing.*;
import java.awt.*;

/** Fenêtre d'authentification : ouvre l'espace correspondant au profil (administrateur ou enseignant). */
public class LoginFrame extends JFrame {
    public LoginFrame(Depot depot) {
        super("Gestion des présences — Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTextField login = new JTextField(16);
        JPasswordField mdp = new JPasswordField(16);
        JButton ok = new JButton("Se connecter");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.add(new JLabel("Identifiant")); form.add(login);
        form.add(new JLabel("Mot de passe")); form.add(mdp);
        JLabel titre = new JLabel("Gestion des présences", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));

        JPanel contenu = new JPanel(new BorderLayout(10, 16));
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        contenu.add(titre, BorderLayout.NORTH);
        JPanel zoneFormulaire = new JPanel(new GridBagLayout());
        zoneFormulaire.add(form);
        contenu.add(zoneFormulaire, BorderLayout.CENTER);
        contenu.add(ok, BorderLayout.SOUTH);
        setContentPane(contenu);
        getRootPane().setDefaultButton(ok);

        ok.addActionListener(e -> {
            try {
                Utilisateur u = new AuthService(depot).connecter(login.getText(), new String(mdp.getPassword()));
                dispose();
                JFrame suite = (u instanceof Enseignant ens) ? new EnseignantFrame(depot, ens) : new AdminFrame(depot, u);
                suite.setVisible(true);
            } catch (AppException ex) {
                Ui.erreur(this, ex.getMessage());
                mdp.setText("");
            }
        });
        pack();
        setLocationRelativeTo(null);
    }
}
