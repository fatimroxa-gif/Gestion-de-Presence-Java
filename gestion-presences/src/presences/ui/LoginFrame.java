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
        JTextField login = new JTextField(20);
        JPasswordField mdp = new JPasswordField(20);
        JButton ok = new JButton("Se connecter");

        JPanel racine = new JPanel(new GridLayout(1, 2));
        JPanel accueil = new JPanel(new GridBagLayout());
        accueil.setBackground(Ui.PRIMAIRE);
        JPanel texteAccueil = new JPanel(new java.awt.GridLayout(0, 1, 0, 16));
        texteAccueil.setOpaque(false);
        JLabel marque = new JLabel("GESTION SCOLAIRE");
        marque.setForeground(new Color(147, 197, 253));
        marque.setFont(marque.getFont().deriveFont(Font.BOLD, 13f));
        JLabel grandTitre = new JLabel("Gestion des\nprésences");
        grandTitre.setText("<html>Gestion des<br>présences</html>");
        grandTitre.setForeground(Color.WHITE);
        grandTitre.setFont(grandTitre.getFont().deriveFont(Font.BOLD, 34f));
        JLabel description = new JLabel("<html>Un suivi simple et clair de<br>l’assiduité de vos étudiants.</html>");
        description.setForeground(new Color(219, 234, 254));
        description.setFont(description.getFont().deriveFont(16f));
        texteAccueil.add(marque);
        texteAccueil.add(grandTitre);
        texteAccueil.add(description);
        accueil.add(texteAccueil);

        JPanel zoneFormulaire = new JPanel(new GridBagLayout());
        zoneFormulaire.setBackground(Ui.FOND);
        JPanel carte = new JPanel(new BorderLayout(0, 20)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Ui.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        carte.setOpaque(false);
        carte.setBorder(BorderFactory.createEmptyBorder(32, 34, 30, 34));
        JLabel titre = new JLabel("Connexion", SwingConstants.LEFT);
        titre.setForeground(Ui.ENCRE);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 25f));
        JLabel aide = new JLabel("Accédez à votre espace de travail");
        aide.setForeground(Ui.TEXTE_DOUX);
        JPanel titres = new JPanel(new BorderLayout(0, 6));
        titres.setOpaque(false);
        titres.add(titre, BorderLayout.NORTH);
        titres.add(aide, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        JLabel labelLogin = new JLabel("Identifiant");
        labelLogin.setFont(labelLogin.getFont().deriveFont(Font.BOLD, 13f));
        login.setPreferredSize(new Dimension(300, 42));
        JLabel labelMdp = new JLabel("Mot de passe");
        labelMdp.setFont(labelMdp.getFont().deriveFont(Font.BOLD, 13f));
        mdp.setPreferredSize(new Dimension(300, 42));
        form.add(labelLogin);
        form.add(login);
        form.add(Box.createVerticalStrut(8));
        form.add(labelMdp);
        form.add(mdp);
        Ui.styliserBouton(ok, true);
        ok.setPreferredSize(new Dimension(300, 44));
        JPanel pied = new JPanel(new BorderLayout(0, 10));
        pied.setOpaque(false);
        pied.add(ok, BorderLayout.NORTH);
        JLabel piedDePage = new JLabel("Connexion réservée au personnel autorisé", SwingConstants.CENTER);
        piedDePage.setForeground(Ui.TEXTE_DOUX);
        piedDePage.setFont(piedDePage.getFont().deriveFont(12f));
        pied.add(piedDePage, BorderLayout.SOUTH);
        carte.add(titres, BorderLayout.NORTH);
        carte.add(form, BorderLayout.CENTER);
        carte.add(pied, BorderLayout.SOUTH);
        zoneFormulaire.add(carte);

        racine.add(accueil);
        racine.add(zoneFormulaire);
        setContentPane(racine);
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
        setSize(940, 580);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
    }
}
