package presences;

import presences.data.Depot;
import presences.ui.LoginFrame;

import javax.swing.*;
import java.nio.file.Path;

/** Point d'entrée. Argument facultatif : chemin du fichier de données (par défaut donnees/presences.dat). */
public class Main {
    public static void main(String[] args) {
        Depot depot = new Depot(Path.of(args.length > 0 ? args[0] : "donnees/presences.dat"));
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
