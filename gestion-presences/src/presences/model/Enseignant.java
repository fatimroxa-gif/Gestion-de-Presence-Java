package presences.model;

public class Enseignant extends Utilisateur {
    private static final long serialVersionUID = 1L;
    public Enseignant(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom, login, motDePasse);
    }
    public Enseignant(int id, String nom, String prenom, String login, String sel, String empreinte) {
        super(id, nom, prenom, login, sel, empreinte);
    }
    @Override public Role getRole() { return Role.ENSEIGNANT; }
}
