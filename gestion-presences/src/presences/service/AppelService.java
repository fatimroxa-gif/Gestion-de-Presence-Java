package presences.service;

import presences.AppException;
import presences.data.Base;
import presences.data.Depot;
import presences.model.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Cas d'utilisation de l'enseignant : appel, historique, consultation des fiches. */
public class AppelService {
    /** Cours = une matière dans une classe, présenté à l'enseignant. */
    public record CoursVue(int affectationId, int classeId, String classeNom, String matiereLibelle) {
        @Override public String toString() { return classeNom + " — " + matiereLibelle; }
    }

    private final Depot depot;
    public AppelService(Depot depot) { this.depot = depot; }
    private Base b() { return depot.base(); }

    /** Seuls les cours attribués à cet enseignant sont retournés. */
    public List<CoursVue> mesCours(int enseignantId) {
        List<CoursVue> res = new ArrayList<>();
        for (Affectation a : b().affectations) {
            if (a.getEnseignantId() == null || a.getEnseignantId() != enseignantId) continue;
            Classe c = b().classes.stream().filter(x -> x.getId() == a.getClasseId()).findFirst().orElseThrow();
            Matiere m = b().matieres.stream().filter(x -> x.getId() == a.getMatiereId()).findFirst().orElseThrow();
            res.add(new CoursVue(a.getId(), c.getId(), c.getNom(), m.getLibelle()));
        }
        res.sort(Comparator.comparing(CoursVue::classeNom).thenComparing(CoursVue::matiereLibelle));
        return res;
    }

    public List<Etudiant> etudiantsDuCours(int enseignantId, int affectationId) {
        Affectation a = affectationAutorisee(enseignantId, affectationId);
        return b().etudiants.stream().filter(e -> e.getClasseId() != null && e.getClasseId() == a.getClasseId())
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    /**
     * Valide l'appel : les étudiants de idsPresents sont présents, tous les autres absents.
     * La fiche reçoit une copie figée des informations et est enregistrée immédiatement.
     */
    public FichePresence enregistrerAppel(int enseignantId, int affectationId, Set<Integer> idsPresents) {
        Affectation a = affectationAutorisee(enseignantId, affectationId);
        List<Etudiant> etudiants = etudiantsDuCours(enseignantId, affectationId);
        if (etudiants.isEmpty()) throw new AppException("Cette classe ne contient aucun étudiant : appel impossible.");
        List<LignePresence> lignes = new ArrayList<>();
        for (Etudiant e : etudiants)
            lignes.add(new LignePresence(e.getMatricule(), e.getNom(), e.getPrenom(), idsPresents.contains(e.getId())));
        Enseignant ens = (Enseignant) b().utilisateurs.stream().filter(u -> u.getId() == enseignantId).findFirst().orElseThrow();
        String classe = b().classes.stream().filter(c -> c.getId() == a.getClasseId()).findFirst().orElseThrow().getNom();
        String matiere = b().matieres.stream().filter(m -> m.getId() == a.getMatiereId()).findFirst().orElseThrow().getLibelle();
        FichePresence f = new FichePresence(b().nouvelId(), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                ens.getId(), ens.getNomComplet(), classe, matiere, lignes);
        b().fiches.add(f);
        depot.sauver();
        return f;
    }

    /** Historique de l'enseignant, du plus récent au plus ancien. */
    public List<FichePresence> historique(int enseignantId) {
        return b().fiches.stream().filter(f -> f.getEnseignantId() == enseignantId)
                .sorted(Comparator.comparing(FichePresence::getDateHeure).reversed().thenComparing(Comparator.comparingInt(FichePresence::getId).reversed()))
                .toList();
    }

    public FichePresence fiche(int enseignantId, int ficheId) {
        return b().fiches.stream().filter(f -> f.getId() == ficheId && f.getEnseignantId() == enseignantId).findFirst()
                .orElseThrow(() -> new AppException("Fiche introuvable ou accès refusé."));
    }

    private Affectation affectationAutorisee(int enseignantId, int affectationId) {
        return b().affectations.stream()
                .filter(a -> a.getId() == affectationId && a.getEnseignantId() != null && a.getEnseignantId() == enseignantId)
                .findFirst().orElseThrow(() -> new AppException("Accès refusé : ce cours ne vous est pas attribué."));
    }
}
