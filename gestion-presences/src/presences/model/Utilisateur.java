package presences.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/** Compte pouvant s'authentifier. Le mot de passe n'est jamais stocké en clair (SHA-256 + sel). */
public abstract class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String nom, prenom, login;
    private final String sel;
    private String empreinte;

    protected Utilisateur(int id, String nom, String prenom, String login, String motDePasse) {
        this.id = id; this.nom = nom; this.prenom = prenom; this.login = login;
        byte[] s = new byte[16];
        new SecureRandom().nextBytes(s);
        this.sel = HexFormat.of().formatHex(s);
        changerMotDePasse(motDePasse);
    }

    /** Constructeur de restauration : conserve le sel et l'empreinte deja stockes. */
    protected Utilisateur(int id, String nom, String prenom, String login, String sel, String empreinte) {
        this.id = id; this.nom = nom; this.prenom = prenom; this.login = login;
        this.sel = sel; this.empreinte = empreinte;
    }

    public abstract Role getRole();

    public boolean verifierMotDePasse(String motDePasse) { return empreinte.equals(hacher(motDePasse)); }
    public void changerMotDePasse(String motDePasse) { this.empreinte = hacher(motDePasse); }

    private String hacher(String motDePasse) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest((sel + motDePasse).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getLogin() { return login; }
    /** Valeur necessaire au depot pour persister le mot de passe sans le texte clair. */
    public String getSel() { return sel; }
    /** Empreinte necessaire au depot pour persister le mot de passe sans le texte clair. */
    public String getEmpreinte() { return empreinte; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setLogin(String login) { this.login = login; }
    public String getNomComplet() { return nom + " " + prenom; }
    @Override public String toString() { return getNomComplet(); }
}
