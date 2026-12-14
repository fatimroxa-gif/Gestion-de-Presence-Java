package presences.ui;

import presences.AppException;

import javax.swing.*;
import java.awt.Component;
import java.time.format.DateTimeFormatter;

/** Petits utilitaires d'interface (messages, gestion des erreurs métier). */
final class Ui {
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private Ui() { }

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
