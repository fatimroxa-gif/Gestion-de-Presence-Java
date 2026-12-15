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
import java.time.format.DateTimeFormatter;

/** Petits utilitaires d'interface (messages, gestion des erreurs métier). */
public final class Ui {
    static final Color FOND = new Color(245, 247, 251);
    static final Color SURFACE = Color.WHITE;
    static final Color ENCRE = new Color(28, 39, 56);
    static final Color TEXTE_DOUX = new Color(100, 116, 139);
    static final Color PRIMAIRE = new Color(31, 78, 121);
    static final Color ACCENT = new Color(17, 128, 121);
    static final Color LIGNE = new Color(226, 232, 240);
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
    }

    static JPanel entete(String titre, String sousTitre, JButton action) {
        JPanel entete = new JPanel(new BorderLayout(16, 0));
        entete.setBackground(PRIMAIRE);
        entete.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JPanel textes = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        textes.setOpaque(false);
        JLabel principal = new JLabel(titre);
        principal.setForeground(Color.WHITE);
        principal.setFont(principal.getFont().deriveFont(Font.BOLD, 20f));
        JLabel detail = new JLabel(sousTitre);
        detail.setForeground(new Color(219, 234, 254));
        detail.setFont(detail.getFont().deriveFont(13f));
        textes.add(principal);
        textes.add(detail);
        entete.add(textes, BorderLayout.CENTER);
        if (action != null) {
            styliserBouton(action, false);
            entete.add(action, BorderLayout.EAST);
        }
        return entete;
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
        entete.setBackground(new Color(237, 242, 248));
        entete.setForeground(ENCRE);
        entete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        DefaultTableCellRenderer lignes = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valeur,
                    boolean selectionne, boolean focus, int ligne, int colonne) {
                Component c = super.getTableCellRendererComponent(t, valeur, selectionne, focus, ligne, colonne);
                if (!selectionne) c.setBackground(ligne % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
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
        bouton.setBackground(principal ? ACCENT : new Color(235, 241, 248));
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
