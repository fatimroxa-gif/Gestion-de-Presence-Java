package presences.model;

import java.io.Serializable;

public class Classe implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String nom;
    public Classe(int id, String nom) { this.id = id; this.nom = nom; }
    public int getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    @Override public String toString() { return nom; }
}
