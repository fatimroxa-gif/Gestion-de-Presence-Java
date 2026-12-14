package presences.model;

import java.io.Serializable;

public class Matiere implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String libelle;
    public Matiere(int id, String libelle) { this.id = id; this.libelle = libelle; }
    public int getId() { return id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    @Override public String toString() { return libelle; }
}
