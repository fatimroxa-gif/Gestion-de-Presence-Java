package presences;

import presences.data.Depot;
import presences.ui.LoginFrame;
import presences.ui.Ui;

import javax.swing.*;
import java.nio.file.Path;

/** Point d'entrée de l'application connectée à MySQL. */
public class Main {
    public static void main(String[] args) {
        Path ancienFichier = Path.of("gestion-presences/donnees/presences.dat");
        if (!java.nio.file.Files.exists(ancienFichier)) ancienFichier = Path.of("donnees/presences.dat");
        Depot depot = new Depot(Path.of("donnees/presences"), ancienFichier);
        try {
            depot.initialiser();
        } catch (AppException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Erreur au démarrage", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
                    if ("Nimbus".equals(info.getName())) UIManager.setLookAndFeel(info.getClassName());
            } catch (Exception ignore) { /* l'apparence par défaut convient */ }
            Ui.appliquerStyle();
            new LoginFrame(depot).setVisible(true);
        });
    }
}
