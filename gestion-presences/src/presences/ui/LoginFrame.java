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
        super("UJSL — Gestion des présences — Connexion");
        Ui.appliquerLogoFenetre(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTextField login = new JTextField(20);
        JPasswordField mdp = new JPasswordField(20);
        JButton ok = new JButton("Se connecter");

        JPanel racine = new JPanel(new GridLayout(1, 2));
        JPanel accueil = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(13, 35, 64), getWidth(), getHeight(), new Color(31, 92, 132)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 15));
                g.fillOval(getWidth() - 170, -100, 300, 300);
                g.fillOval(-130, getHeight() - 145, 300, 300);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        accueil.setOpaque(false);
        JPanel texteAccueil = new JPanel();
        texteAccueil.setLayout(new BoxLayout(texteAccueil, BoxLayout.Y_AXIS));
        texteAccueil.setOpaque(false);
        JPanel marque = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        marque.setOpaque(false);
        marque.add(new LogoEcole(68));
        JPanel nomMarque = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        nomMarque.setOpaque(false);
        JLabel ligne1 = new JLabel("UJSL");
        ligne1.setForeground(new Color(147, 197, 253));
        ligne1.setFont(ligne1.getFont().deriveFont(Font.BOLD, 12f));
        JLabel ligne2 = new JLabel("GESTION DES PRÉSENCES");
        ligne2.setForeground(Color.WHITE);
        ligne2.setFont(ligne2.getFont().deriveFont(Font.BOLD, 15f));
        nomMarque.add(ligne1);
        nomMarque.add(ligne2);
        marque.add(nomMarque);
        JLabel rubrique = new JLabel("PORTAIL DU PERSONNEL");
        rubrique.setForeground(new Color(110, 231, 221));
        rubrique.setFont(rubrique.getFont().deriveFont(Font.BOLD, 12f));
        JLabel grandTitre = new JLabel("<html>Chaque présence<br>compte.</html>");
        grandTitre.setForeground(Color.WHITE);
        grandTitre.setFont(grandTitre.getFont().deriveFont(Font.BOLD, 32f));
        JLabel description = new JLabel("<html>Un espace unique pour suivre les appels,<br>les classes et la progression des étudiants.</html>");
        description.setForeground(new Color(219, 234, 254));
        description.setFont(description.getFont().deriveFont(15f));
        JLabel accroche = new JLabel("Présence • Suivi • Réussite");
        accroche.setForeground(new Color(191, 219, 254));
        accroche.setFont(accroche.getFont().deriveFont(Font.ITALIC, 13f));
        texteAccueil.add(marque);
        texteAccueil.add(Box.createVerticalStrut(48));
        texteAccueil.add(rubrique);
        texteAccueil.add(Box.createVerticalStrut(14));
        texteAccueil.add(grandTitre);
        texteAccueil.add(Box.createVerticalStrut(14));
        texteAccueil.add(description);
        texteAccueil.add(Box.createVerticalStrut(28));
        texteAccueil.add(accroche);
        GridBagConstraints accueilContraintes = new GridBagConstraints();
        accueilContraintes.gridx = 0; accueilContraintes.gridy = 0;
        accueilContraintes.anchor = GridBagConstraints.WEST;
        accueilContraintes.fill = GridBagConstraints.HORIZONTAL;
        accueilContraintes.weightx = 1;
        accueilContraintes.insets = new Insets(36, 44, 36, 34);
        accueil.add(texteAccueil, accueilContraintes);

        JPanel zoneFormulaire = new JPanel(new GridBagLayout());
        zoneFormulaire.setBackground(Ui.FOND);
        JPanel carte = new JPanel(new BorderLayout(0, 20)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 24));
                g2.fillRoundRect(2, 5, getWidth() - 4, getHeight() - 5, 26, 26);
                g2.setColor(Ui.SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 5, 26, 26);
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
        Ui.styliserChamp(login);
        JLabel labelMdp = new JLabel("Mot de passe");
        labelMdp.setFont(labelMdp.getFont().deriveFont(Font.BOLD, 13f));
        mdp.setPreferredSize(new Dimension(300, 42));
        Ui.styliserChamp(mdp);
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
