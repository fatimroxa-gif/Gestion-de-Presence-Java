package presences.model;

import java.io.Serializable;

/**
 * Matière enseignée dans une classe, avec l'enseignant désigné (null tant qu'il n'est pas désigné).
 * Le couple (classe, matière) est unique : une matière d'une classe n'a qu'un seul enseignant.
 */
public class Affectation implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id, classeId, matiereId;
    private Integer enseignantId;

    public Affectation(int id, int classeId, int matiereId, Integer enseignantId) {
        this.id = id; this.classeId = classeId; this.matiereId = matiereId; this.enseignantId = enseignantId;
    }
    public int getId() { return id; }
    public int getClasseId() { return classeId; }
    public int getMatiereId() { return matiereId; }
    public Integer getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Integer enseignantId) { this.enseignantId = enseignantId; }
}
