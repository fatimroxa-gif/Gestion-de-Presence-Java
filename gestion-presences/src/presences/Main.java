package presences;

import presences.data.Depot;
import presences.ui.LoginFrame;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Path;

/** Point d'entrée. Argument facultatif : chemin de la base SQLite (par défaut donnees/presences.sqlite). */
public class Main {
    public static void main(String[] args) {
        Path dossierProjet = Files.isDirectory(Path.of("gestion-presences"))
                ? Path.of("gestion-presences") : Path.of(".");
        Path fichierBase = Path.of(args.length > 0 ? args[0]
                : dossierProjet.resolve("donnees/presences.sqlite").toString());
        Depot depot = new Depot(fichierBase, fichierBase.resolveSibling("presences.dat"));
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
            new LoginFrame(depot).setVisible(true);
        });
    }
}
