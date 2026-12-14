package presences.model;

import java.io.Serializable;

/** Un étudiant appartient à au plus une classe (classeId, null si non affecté). */
public class Etudiant implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String matricule, nom, prenom;
    private Integer classeId;

    public Etudiant(int id, String matricule, String nom, String prenom, Integer classeId) {
        this.id = id; this.matricule = matricule; this.nom = nom; this.prenom = prenom; this.classeId = classeId;
    }
    public int getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public Integer getClasseId() { return classeId; }
    public void setMatricule(String m) { this.matricule = m; }
    public void setNom(String n) { this.nom = n; }
    public void setPrenom(String p) { this.prenom = p; }
    public void setClasseId(Integer c) { this.classeId = c; }
    public String getNomComplet() { return nom + " " + prenom; }
    @Override public String toString() { return matricule + " - " + getNomComplet(); }
}
