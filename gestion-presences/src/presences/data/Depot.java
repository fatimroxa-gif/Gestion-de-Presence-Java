package presences.data;

import presences.AppException;
import java.io.*;
import java.nio.file.*;

/** Stockage persistant : la Base est sérialisée dans un fichier, écrit de façon sûre (fichier temporaire puis remplacement). */
public class Depot {
    private final Path fichier;
    private Base base;

    public Depot(Path fichier) { this.fichier = fichier; }

    public Base base() { return base; }

    /** Charge le fichier s'il existe ; sinon crée une base de démonstration. */
    public void initialiser() {
        if (Files.exists(fichier)) {
            base = charger();
        } else {
            base = new Base();
            DonneesDemo.remplir(base);
            sauver();
        }
    }

    private Base charger() {
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(fichier)))) {
            return (Base) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new AppException("Lecture des données impossible : " + fichier, e);
        }
    }

    public synchronized void sauver() {
        try {
            Path dossier = fichier.toAbsolutePath().getParent();
            Files.createDirectories(dossier);
            Path temp = dossier.resolve(fichier.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeObject(base);
            }
            Files.move(temp, fichier, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new AppException("Enregistrement des données impossible : " + fichier, e);
        }
    }
}
