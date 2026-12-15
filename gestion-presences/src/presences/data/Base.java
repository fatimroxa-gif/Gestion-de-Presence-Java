package presences.data;

import presences.model.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Ensemble des données de l'application (ce qui est écrit sur disque). */
public class Base implements Serializable {
    private static final long serialVersionUID = 1L;
    public final List<Utilisateur> utilisateurs = new ArrayList<>();
    public final List<Etudiant> etudiants = new ArrayList<>();
    public final List<Classe> classes = new ArrayList<>();
    public final List<Matiere> matieres = new ArrayList<>();
    public final List<Affectation> affectations = new ArrayList<>();
    public final List<FichePresence> fiches = new ArrayList<>();
    private int prochainId = 1;

    public int nouvelId() { return prochainId++; }

    /** Repositionne le compteur après restauration d'identifiants SQL existants. */
    public void recalerProchainId(int prochainId) {
        this.prochainId = Math.max(this.prochainId, prochainId);
    }
}
