package presences.ui;

import presences.AppException;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;

/** Petits utilitaires d'interface (messages, gestion des erreurs métier). */
public final class Ui {
    static final Color FOND = new Color(229, 239, 255);
    static final Color SURFACE = new Color(248, 251, 255);
    static final Color ENCRE = new Color(20, 43, 82);
    static final Color TEXTE_DOUX = new Color(76, 101, 143);
    static final Color PRIMAIRE = new Color(20, 63, 145);
    static final Color ACCENT = new Color(37, 99, 235);
    static final Color LIGNE = new Color(194, 214, 245);
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private Ui() { }

    /** Palette et typographie communes, appliquées avant l'ouverture des fenêtres. */
    public static void appliquerStyle() {
        Font texte = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("defaultFont", texte);
        UIManager.put("Panel.background", FOND);
        UIManager.put("OptionPane.background", FOND);
        UIManager.put("Label.foreground", ENCRE);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("TextField.font", texte);
        UIManager.put("PasswordField.font", texte);
        UIManager.put("ComboBox.font", texte);
        UIManager.put("Button.font", texte.deriveFont(Font.BOLD));
        UIManager.put("TabbedPane.font", texte.deriveFont(Font.BOLD));
        UIManager.put("Table.font", texte);
        UIManager.put("TableHeader.font", texte.deriveFont(Font.BOLD));
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", ENCRE);
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", ENCRE);
        UIManager.put("nimbusBase", PRIMAIRE);
        UIManager.put("nimbusBlueGrey", new Color(226, 232, 240));
        UIManager.put("nimbusLightBackground", SURFACE);
        UIManager.put("control", FOND);
        UIManager.put("TabbedPane.contentAreaColor", SURFACE);
        UIManager.put("TabbedPane.focus", ACCENT);
        UIManager.put("TabbedPane.selected", new Color(217, 232, 255));
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(LIGNE));
    }

    static JPanel entete(String titre, String sousTitre, JButton action) {
        JPanel entete = new JPanel(new BorderLayout(16, 0));
        entete.setBackground(PRIMAIRE);
        entete.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JPanel textes = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        textes.setOpaque(false);
        JLabel principal = new JLabel("UJSL  ·  " + titre);
        principal.setForeground(Color.WHITE);
        principal.setFont(principal.getFont().deriveFont(Font.BOLD, 20f));
        JLabel detail = new JLabel(sousTitre);
        detail.setForeground(new Color(219, 234, 254));
        detail.setFont(detail.getFont().deriveFont(13f));
        textes.add(principal);
        textes.add(detail);
        JPanel identite = new JPanel(new BorderLayout(14, 0));
        identite.setOpaque(false);
        identite.add(new LogoEcole(48), BorderLayout.WEST);
        identite.add(textes, BorderLayout.CENTER);
        entete.add(identite, BorderLayout.CENTER);
        if (action != null) {
            styliserBouton(action, false);
            entete.add(action, BorderLayout.EAST);
        }
        return entete;
    }

    static void appliquerLogoFenetre(JFrame fenetre) {
        LogoEcole logo = new LogoEcole(96);
        logo.setSize(96, 96);
        BufferedImage image = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        logo.paint(g);
        g.dispose();
        fenetre.setIconImage(image);
    }

    static JPanel carteStat(String titre, String valeur, String detail, Color couleur) {
        JPanel carte = new JPanel(new BorderLayout(0, 6));
        carte.setBackground(SURFACE);
        carte.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LIGNE),
                BorderFactory.createEmptyBorder(0, 14, 12, 14)));
        JPanel barre = new JPanel();
        barre.setBackground(couleur);
        barre.setPreferredSize(new Dimension(10, 5));
        carte.add(barre, BorderLayout.NORTH);
        JPanel contenu = new JPanel(new BorderLayout(0, 4));
        contenu.setOpaque(false);
        JLabel nom = new JLabel(titre.toUpperCase(java.util.Locale.FRENCH));
        nom.setForeground(TEXTE_DOUX);
        nom.setFont(nom.getFont().deriveFont(Font.BOLD, 11f));
        JLabel chiffre = new JLabel(valeur);
        chiffre.setForeground(ENCRE);
        chiffre.setFont(chiffre.getFont().deriveFont(Font.BOLD, 26f));
        JLabel note = new JLabel(detail);
        note.setForeground(TEXTE_DOUX);
        note.setFont(note.getFont().deriveFont(12f));
        contenu.add(nom, BorderLayout.NORTH);
        contenu.add(chiffre, BorderLayout.CENTER);
        contenu.add(note, BorderLayout.SOUTH);
        JPanel marge = new JPanel(new BorderLayout());
        marge.setOpaque(false);
        marge.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        marge.add(contenu, BorderLayout.CENTER);
        carte.add(marge, BorderLayout.CENTER);
        return carte;
    }

    static void styliserTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LIGNE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(ENCRE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(ENCRE);
        JTableHeader entete = table.getTableHeader();
        entete.setReorderingAllowed(false);
        entete.setPreferredSize(new Dimension(entete.getPreferredSize().width, 38));
        entete.setBackground(new Color(219, 233, 255));
        entete.setForeground(ENCRE);
        entete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        DefaultTableCellRenderer lignes = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valeur,
                    boolean selectionne, boolean focus, int ligne, int colonne) {
                Component c = super.getTableCellRendererComponent(t, valeur, selectionne, focus, ligne, colonne);
                if (!selectionne) c.setBackground(ligne % 2 == 0 ? Color.WHITE : new Color(242, 247, 255));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, lignes);
        table.setDefaultRenderer(String.class, lignes);
        table.setDefaultRenderer(Integer.class, lignes);
    }

    static void styliserBouton(JButton bouton, boolean principal) {
        bouton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bouton.setForeground(principal ? Color.WHITE : ENCRE);
        bouton.setBackground(principal ? ACCENT : new Color(218, 232, 255));
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    static void styliserBoutonDanger(JButton bouton) {
        bouton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bouton.setForeground(new Color(153, 27, 27));
        bouton.setBackground(new Color(254, 226, 226));
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    static void styliserChamp(JComponent champ) {
        champ.setBackground(SURFACE);
        champ.setForeground(ENCRE);
        champ.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LIGNE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    static void erreur(Component parent, String message) { JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE); }
    static void info(Component parent, String message) { JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE); }
    static boolean confirmer(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Exécute une action en affichant proprement les erreurs métier. */
    static void agir(Component parent, Runnable action) {
        try {
            action.run();
        } catch (AppException e) {
            erreur(parent, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            erreur(parent, "Erreur inattendue : " + e);
        }
    }
}
