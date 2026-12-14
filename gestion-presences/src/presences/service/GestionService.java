package presences.service;

import presences.AppException;
import presences.data.Base;
import presences.data.Depot;
import presences.model.*;

import java.util.Comparator;
import java.util.List;

/** Cas d'utilisation de l'administrateur : gestion des référentiels et des affectations. */
public class GestionService {
    private final Depot depot;
    public GestionService(Depot depot) { this.depot = depot; }
    private Base b() { return depot.base(); }

    private static String requis(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) throw new AppException("Le champ « " + champ + " » est obligatoire.");
        return valeur.trim();
    }

    // ---------- Lectures ----------
    public List<Etudiant> etudiants() {
        return b().etudiants.stream().sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER)).toList();
    }
    public List<Classe> classes() { return b().classes.stream().sorted(Comparator.comparing(Classe::getNom, String.CASE_INSENSITIVE_ORDER)).toList(); }
    public List<Matiere> matieres() { return b().matieres.stream().sorted(Comparator.comparing(Matiere::getLibelle, String.CASE_INSENSITIVE_ORDER)).toList(); }
    public List<Enseignant> enseignants() {
        return b().utilisateurs.stream().filter(u -> u instanceof Enseignant).map(u -> (Enseignant) u)
                .sorted(Comparator.comparing(Enseignant::getNom, String.CASE_INSENSITIVE_ORDER)).toList();
    }
    public List<Affectation> affectations() { return List.copyOf(b().affectations); }

    public Classe classe(Integer id) { return id == null ? null : b().classes.stream().filter(c -> c.getId() == id).findFirst().orElse(null); }
    public Matiere matiere(Integer id) { return id == null ? null : b().matieres.stream().filter(m -> m.getId() == id).findFirst().orElse(null); }
    public Enseignant enseignant(Integer id) { return id == null ? null : enseignants().stream().filter(e -> e.getId() == id).findFirst().orElse(null); }
    public Etudiant etudiant(int id) { return b().etudiants.stream().filter(e -> e.getId() == id).findFirst().orElse(null); }
    public Affectation affectation(int id) { return b().affectations.stream().filter(a -> a.getId() == id).findFirst().orElse(null); }
    public String nomClasse(Integer id) { Classe c = classe(id); return c == null ? "(aucune)" : c.getNom(); }
    public long effectif(int classeId) { return b().etudiants.stream().filter(e -> e.getClasseId() != null && e.getClasseId() == classeId).count(); }

    // ---------- Étudiants ----------
    public Etudiant ajouterEtudiant(String matricule, String nom, String prenom, Integer classeId) {
        String m = requis(matricule, "Matricule");
        verifierMatriculeLibre(m, null);
        verifierClasseExiste(classeId);
        Etudiant e = new Etudiant(b().nouvelId(), m, requis(nom, "Nom"), requis(prenom, "Prénom"), classeId);
        b().etudiants.add(e);
        depot.sauver();
        return e;
    }
    public void modifierEtudiant(int id, String matricule, String nom, String prenom, Integer classeId) {
        Etudiant e = etudiantOuErreur(id);
        String m = requis(matricule, "Matricule");
        verifierMatriculeLibre(m, id);
        verifierClasseExiste(classeId);
        e.setMatricule(m); e.setNom(requis(nom, "Nom")); e.setPrenom(requis(prenom, "Prénom")); e.setClasseId(classeId);
        depot.sauver();
    }
    /** Affecte l'étudiant à une seule classe (null = retirer de sa classe). */
    public void affecterEtudiantAClasse(int etudiantId, Integer classeId) {
        Etudiant e = etudiantOuErreur(etudiantId);
        verifierClasseExiste(classeId);
        e.setClasseId(classeId);
        depot.sauver();
    }
    public void supprimerEtudiant(int id) {
        b().etudiants.remove(etudiantOuErreur(id));
        depot.sauver();   // les fiches déjà validées conservent leur copie des lignes
    }
    private Etudiant etudiantOuErreur(int id) {
        Etudiant e = etudiant(id);
        if (e == null) throw new AppException("Étudiant introuvable.");
        return e;
    }
    private void verifierMatriculeLibre(String m, Integer sauf) {
        boolean pris = b().etudiants.stream().anyMatch(e -> e.getMatricule().equalsIgnoreCase(m) && (sauf == null || e.getId() != sauf));
        if (pris) throw new AppException("Ce matricule existe déjà : " + m);
    }
    private void verifierClasseExiste(Integer classeId) {
        if (classeId != null && classe(classeId) == null) throw new AppException("Classe introuvable.");
    }

    // ---------- Classes ----------
    public Classe ajouterClasse(String nom) {
        String n = requis(nom, "Nom de la classe");
        verifierNomClasseLibre(n, null);
        Classe c = new Classe(b().nouvelId(), n);
        b().classes.add(c);
        depot.sauver();
        return c;
    }
    public void modifierClasse(int id, String nom) {
        Classe c = classe(id);
        if (c == null) throw new AppException("Classe introuvable.");
        String n = requis(nom, "Nom de la classe");
        verifierNomClasseLibre(n, id);
        c.setNom(n);
        depot.sauver();
    }
    public void supprimerClasse(int id) {
        Classe c = classe(id);
        if (c == null) throw new AppException("Classe introuvable.");
        if (effectif(id) > 0) throw new AppException("Impossible : la classe contient encore des étudiants.");
        if (b().affectations.stream().anyMatch(a -> a.getClasseId() == id)) throw new AppException("Impossible : des matières sont définies pour cette classe.");
        b().classes.remove(c);
        depot.sauver();
    }
    private void verifierNomClasseLibre(String n, Integer sauf) {
        if (b().classes.stream().anyMatch(c -> c.getNom().equalsIgnoreCase(n) && (sauf == null || c.getId() != sauf)))
            throw new AppException("Cette classe existe déjà : " + n);
    }

    // ---------- Matières ----------
    public Matiere ajouterMatiere(String libelle) {
        String l = requis(libelle, "Libellé de la matière");
        verifierLibelleLibre(l, null);
        Matiere m = new Matiere(b().nouvelId(), l);
        b().matieres.add(m);
        depot.sauver();
        return m;
    }
    public void modifierMatiere(int id, String libelle) {
        Matiere m = matiere(id);
        if (m == null) throw new AppException("Matière introuvable.");
        String l = requis(libelle, "Libellé de la matière");
        verifierLibelleLibre(l, id);
        m.setLibelle(l);
        depot.sauver();
    }
    public void supprimerMatiere(int id) {
        Matiere m = matiere(id);
        if (m == null) throw new AppException("Matière introuvable.");
        if (b().affectations.stream().anyMatch(a -> a.getMatiereId() == id)) throw new AppException("Impossible : cette matière est enseignée dans au moins une classe.");
        b().matieres.remove(m);
        depot.sauver();
    }
    private void verifierLibelleLibre(String l, Integer sauf) {
        if (b().matieres.stream().anyMatch(m -> m.getLibelle().equalsIgnoreCase(l) && (sauf == null || m.getId() != sauf)))
            throw new AppException("Cette matière existe déjà : " + l);
    }

    // ---------- Enseignants ----------
    public Enseignant ajouterEnseignant(String nom, String prenom, String login, String motDePasse) {
        String lg = requis(login, "Identifiant");
        verifierLoginLibre(lg, null);
        if (motDePasse == null || motDePasse.length() < 4) throw new AppException("Le mot de passe doit contenir au moins 4 caractères.");
        Enseignant e = new Enseignant(b().nouvelId(), requis(nom, "Nom"), requis(prenom, "Prénom"), lg, motDePasse);
        b().utilisateurs.add(e);
        depot.sauver();
        return e;
    }
    /** Un mot de passe vide laisse le mot de passe actuel inchangé. */
    public void modifierEnseignant(int id, String nom, String prenom, String login, String motDePasse) {
        Enseignant e = enseignant(id);
        if (e == null) throw new AppException("Enseignant introuvable.");
        String lg = requis(login, "Identifiant");
        verifierLoginLibre(lg, id);
        e.setNom(requis(nom, "Nom")); e.setPrenom(requis(prenom, "Prénom")); e.setLogin(lg);
        if (motDePasse != null && !motDePasse.isEmpty()) {
            if (motDePasse.length() < 4) throw new AppException("Le mot de passe doit contenir au moins 4 caractères.");
            e.changerMotDePasse(motDePasse);
        }
        depot.sauver();
    }
    public void supprimerEnseignant(int id) {
        Enseignant e = enseignant(id);
        if (e == null) throw new AppException("Enseignant introuvable.");
        if (b().affectations.stream().anyMatch(a -> a.getEnseignantId() != null && a.getEnseignantId() == id))
            throw new AppException("Impossible : cet enseignant est désigné pour au moins un cours.");
        b().utilisateurs.remove(e);
        depot.sauver();
    }
    private void verifierLoginLibre(String login, Integer sauf) {
        if (b().utilisateurs.stream().anyMatch(u -> u.getLogin().equalsIgnoreCase(login) && (sauf == null || u.getId() != sauf)))
            throw new AppException("Cet identifiant est déjà utilisé : " + login);
    }

    // ---------- Affectations (matière d'une classe + enseignant) ----------
    /**
     * Définit la matière dans la classe et désigne son enseignant (null = pas encore désigné).
     * Si le couple (classe, matière) existe déjà, seul l'enseignant est remplacé : un seul enseignant par couple.
     */
    public Affectation affecter(int classeId, int matiereId, Integer enseignantId) {
        if (classe(classeId) == null) throw new AppException("Classe introuvable.");
        if (matiere(matiereId) == null) throw new AppException("Matière introuvable.");
        if (enseignantId != null && enseignant(enseignantId) == null) throw new AppException("Enseignant introuvable.");
        Affectation a = b().affectations.stream()
                .filter(x -> x.getClasseId() == classeId && x.getMatiereId() == matiereId).findFirst().orElse(null);
        if (a == null) {
            a = new Affectation(b().nouvelId(), classeId, matiereId, enseignantId);
            b().affectations.add(a);
        } else {
            a.setEnseignantId(enseignantId);
        }
        depot.sauver();
        return a;
    }
    public void retirerAffectation(int id) {
        Affectation a = affectation(id);
        if (a == null) throw new AppException("Affectation introuvable.");
        b().affectations.remove(a);
        depot.sauver();
    }
}
