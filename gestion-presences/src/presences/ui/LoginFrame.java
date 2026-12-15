package presences.ui;

import presences.AppException;
import presences.data.Depot;
import presences.model.Enseignant;
import presences.model.Utilisateur;
import presences.service.AuthService;

import javax.swing.*;
import java.awt.*;

/** Fenêtre de connexion centrée, aux couleurs de l'UJSL. */
public class LoginFrame extends JFrame {
    public LoginFrame(Depot depot) {
        super("UJSL — Gestion des présences — Connexion");
        Ui.appliquerLogoFenetre(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTextField login = new JTextField(20);
        JPasswordField mdp = new JPasswordField(20);
        JButton ok = new JButton("Se connecter");

        JPanel fond = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(37, 122, 242), getWidth(), getHeight(), new Color(10, 50, 125)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 20));
                g.fillOval(-150, -170, 440, 440);
                g.fillOval(getWidth() - 250, getHeight() - 250, 420, 420);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        fond.setOpaque(false);

        JPanel carte = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(4, 25, 68, 70));
                g.fillRoundRect(3, 8, getWidth() - 6, getHeight() - 10, 30, 30);
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 10, 30, 30);
                g.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBorder(BorderFactory.createEmptyBorder(30, 42, 28, 42));
        carte.setPreferredSize(new Dimension(470, 550));
        carte.setMinimumSize(new Dimension(420, 510));
        carte.setMaximumSize(new Dimension(470, 550));

        JPanel marque = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        marque.setOpaque(false);
        marque.setAlignmentX(Component.CENTER_ALIGNMENT);
        marque.add(new LogoEcole(72));
        JPanel nomEcole = new JPanel();
        nomEcole.setOpaque(false);
        nomEcole.setLayout(new BoxLayout(nomEcole, BoxLayout.Y_AXIS));
        JLabel ujsl = new JLabel("UJSL");
        ujsl.setForeground(Ui.PRIMAIRE);
        ujsl.setFont(ujsl.getFont().deriveFont(Font.BOLD, 25f));
        JLabel nomApplication = new JLabel("GESTION DES PRÉSENCES");
        nomApplication.setForeground(Ui.TEXTE_DOUX);
        nomApplication.setFont(nomApplication.getFont().deriveFont(Font.BOLD, 11f));
        nomEcole.add(Box.createVerticalGlue());
        nomEcole.add(ujsl);
        nomEcole.add(Box.createVerticalStrut(4));
        nomEcole.add(nomApplication);
        nomEcole.add(Box.createVerticalGlue());
        marque.add(nomEcole);

        JLabel bienvenue = new JLabel("Bienvenue", SwingConstants.CENTER);
        bienvenue.setForeground(Ui.ENCRE);
        bienvenue.setFont(bienvenue.getFont().deriveFont(Font.BOLD, 27f));
        bienvenue.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sousTitre = new JLabel("Connectez-vous à votre espace de travail", SwingConstants.CENTER);
        sousTitre.setForeground(Ui.TEXTE_DOUX);
        sousTitre.setFont(sousTitre.getFont().deriveFont(14f));
        sousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        JLabel labelLogin = new JLabel("Identifiant");
        labelLogin.setFont(labelLogin.getFont().deriveFont(Font.BOLD, 13f));
        JLabel labelMdp = new JLabel("Mot de passe");
        labelMdp.setFont(labelMdp.getFont().deriveFont(Font.BOLD, 13f));
        login.setPreferredSize(new Dimension(270, 44));
        mdp.setPreferredSize(new Dimension(270, 44));
        Ui.styliserChamp(login);
        Ui.styliserChamp(mdp);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(6, 0, 6, 14);
        c.anchor = GridBagConstraints.LINE_START;
        c.gridx = 0;
        c.weightx = 0;
        form.add(labelLogin, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        form.add(login, c);
        c.gridy = 1;
        c.gridx = 0;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(6, 0, 6, 14);
        form.add(labelMdp, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        form.add(mdp, c);

        Ui.styliserBouton(ok, true);
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setPreferredSize(new Dimension(350, 48));
        ok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel securite = new JLabel("Accès réservé au personnel de l’UJSL", SwingConstants.CENTER);
        securite.setForeground(Ui.TEXTE_DOUX);
        securite.setFont(securite.getFont().deriveFont(12f));
        securite.setAlignmentX(Component.CENTER_ALIGNMENT);

        carte.add(marque);
        carte.add(Box.createVerticalStrut(24));
        carte.add(bienvenue);
        carte.add(Box.createVerticalStrut(5));
        carte.add(sousTitre);
        carte.add(Box.createVerticalStrut(25));
        carte.add(form);
        carte.add(Box.createVerticalStrut(22));
        carte.add(ok);
        carte.add(Box.createVerticalStrut(18));
        carte.add(securite);

        fond.add(carte);
        setContentPane(fond);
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
        setSize(1000, 720);
        setMinimumSize(new Dimension(820, 620));
        setLocationRelativeTo(null);
    }
}
