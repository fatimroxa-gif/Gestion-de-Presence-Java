package presences.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fiche de présence validée. Elle est immuable et contient des COPIES (noms, libellés, lignes) :
 * les modifications ultérieures des étudiants, classes ou matières ne l'affectent donc pas.
 */
public final class FichePresence implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id, enseignantId;
    private final LocalDateTime dateHeure;
    private final String enseignantNom, classeNom, matiereLibelle;
    private final List<LignePresence> lignes;

    public FichePresence(int id, LocalDateTime dateHeure, int enseignantId, String enseignantNom,
                         String classeNom, String matiereLibelle, List<LignePresence> lignes) {
        this.id = id; this.dateHeure = dateHeure; this.enseignantId = enseignantId; this.enseignantNom = enseignantNom;
        this.classeNom = classeNom; this.matiereLibelle = matiereLibelle;
        this.lignes = Collections.unmodifiableList(new ArrayList<>(lignes));
    }
    public int getId() { return id; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public int getEnseignantId() { return enseignantId; }
    public String getEnseignantNom() { return enseignantNom; }
    public String getClasseNom() { return classeNom; }
    public String getMatiereLibelle() { return matiereLibelle; }
    public List<LignePresence> getLignes() { return lignes; }
    public long getNbPresents() { return lignes.stream().filter(LignePresence::present).count(); }
    public long getNbAbsents() { return lignes.size() - getNbPresents(); }
}
