package presences.model;

public class Administrateur extends Utilisateur {
    private static final long serialVersionUID = 1L;
    public Administrateur(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom, login, motDePasse);
    }
    public Administrateur(int id, String nom, String prenom, String login, String sel, String empreinte) {
        super(id, nom, prenom, login, sel, empreinte);
    }
    @Override public Role getRole() { return Role.ADMINISTRATEUR; }
}
