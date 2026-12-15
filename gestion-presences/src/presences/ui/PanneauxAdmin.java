package presences.ui;

import presences.AppException;
import presences.model.*;
import presences.service.GestionService;

import javax.swing.*;
import java.util.List;
import java.util.Vector;

/** Les cinq écrans de l'administrateur. */
final class PanneauxAdmin {
    private PanneauxAdmin() { }

    /** Remplit une liste déroulante en conservant la sélection ; avecVide ajoute un choix « aucun ». */
    @SuppressWarnings("unchecked")
    private static <T> void charger(JComboBox<T> combo, List<T> elements, boolean avecVide) {
        T selection = (T) combo.getSelectedItem();
        Vector<T> v = new Vector<>();
        if (avecVide) v.add(null);
        v.addAll(elements);
        combo.setModel(new DefaultComboBoxModel<>(v));
        if (selection != null) combo.setSelectedItem(selection);   // sinon on garde le choix par défaut du modèle
    }

    private static Integer idDe(Classe c) { return c == null ? null : c.getId(); }

    // ------------------------------------------------------------------------------------ Étudiants
    static class Etudiants extends PanneauCrud {
        private final GestionService gs;
        private final JTextField matricule = new JTextField(), nom = new JTextField(), prenom = new JTextField();
        private final JComboBox<Classe> classe = new JComboBox<>();

        Etudiants(GestionService gs) {
            super("ID", "Matricule", "Nom", "Prénom", "Classe");
            this.gs = gs;
            formulaire.setLayout(new java.awt.GridBagLayout());
            champEnColonnes("Matricule", matricule, 0);
            champEnColonnes("Nom", nom, 1);
            champEnColonnes("Prénom", prenom, 2);
            champEnColonnes("Classe", classe, 3);
            JButton affecter = new JButton("Affecter à la classe choisie");
            affecter.addActionListener(e -> {
                Integer id = idSelectionne();
                if (id == null) { Ui.info(this, "Sélectionnez d'abord un étudiant."); return; }
                Ui.agir(this, () -> { gs.affecterEtudiantAClasse(id, idDe((Classe) classe.getSelectedItem())); rafraichir(); });
            });
            boutons.add(affecter);
            rafraichir();
        }
        @Override void rafraichir() {
            charger(classe, gs.classes(), true);
            modele.setRowCount(0);
            for (Etudiant e : gs.etudiants())
                modele.addRow(new Object[]{e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(), gs.nomClasse(e.getClasseId())});
        }
        @Override void ajouter() { gs.ajouterEtudiant(matricule.getText(), nom.getText(), prenom.getText(), idDe((Classe) classe.getSelectedItem())); vider(); }
        @Override void modifier(int id) { gs.modifierEtudiant(id, matricule.getText(), nom.getText(), prenom.getText(), idDe((Classe) classe.getSelectedItem())); }
        @Override void supprimer(int id) { gs.supprimerEtudiant(id); vider(); }
        @Override void remplir(int id) {
            Etudiant e = gs.etudiant(id);
            if (e == null) return;
            matricule.setText(e.getMatricule()); nom.setText(e.getNom()); prenom.setText(e.getPrenom());
            classe.setSelectedItem(gs.classe(e.getClasseId()));
        }
        @Override void vider() { matricule.setText(""); nom.setText(""); prenom.setText(""); classe.setSelectedItem(null); }
    }

    // ------------------------------------------------------------------------------------ Classes
    static class Classes extends PanneauCrud {
        private final GestionService gs;
        private final JTextField nom = new JTextField();

        Classes(GestionService gs) {
            super("ID", "Nom de la classe", "Effectif");
            this.gs = gs;
            champ("Nom de la classe", nom);
            rafraichir();
        }
        @Override void rafraichir() {
            modele.setRowCount(0);
            for (Classe c : gs.classes()) modele.addRow(new Object[]{c.getId(), c.getNom(), gs.effectif(c.getId())});
        }
        @Override void ajouter() { gs.ajouterClasse(nom.getText()); vider(); }
        @Override void modifier(int id) { gs.modifierClasse(id, nom.getText()); }
        @Override void supprimer(int id) { gs.supprimerClasse(id); vider(); }
        @Override void remplir(int id) { Classe c = gs.classe(id); if (c != null) nom.setText(c.getNom()); }
        @Override void vider() { nom.setText(""); }
    }

    // ------------------------------------------------------------------------------------ Matières
    static class Matieres extends PanneauCrud {
        private final GestionService gs;
        private final JTextField libelle = new JTextField();

        Matieres(GestionService gs) {
            super("ID", "Matière");
            this.gs = gs;
            champ("Libellé de la matière", libelle);
            rafraichir();
        }
        @Override void rafraichir() {
            modele.setRowCount(0);
            for (Matiere m : gs.matieres()) modele.addRow(new Object[]{m.getId(), m.getLibelle()});
        }
        @Override void ajouter() { gs.ajouterMatiere(libelle.getText()); vider(); }
        @Override void modifier(int id) { gs.modifierMatiere(id, libelle.getText()); }
        @Override void supprimer(int id) { gs.supprimerMatiere(id); vider(); }
        @Override void remplir(int id) { Matiere m = gs.matiere(id); if (m != null) libelle.setText(m.getLibelle()); }
        @Override void vider() { libelle.setText(""); }
    }

    // ------------------------------------------------------------------------------------ Enseignants
    static class Enseignants extends PanneauCrud {
        private final GestionService gs;
        private final JTextField nom = new JTextField(), prenom = new JTextField(), login = new JTextField();
        private final JPasswordField mdp = new JPasswordField();

        Enseignants(GestionService gs) {
            super("ID", "Nom", "Prénom", "Identifiant");
            this.gs = gs;
            champ("Nom", nom); champ("Prénom", prenom); champ("Identifiant", login);
            champ("Mot de passe (vide = inchangé)", mdp);
            rafraichir();
        }
        @Override void rafraichir() {
            modele.setRowCount(0);
            for (Enseignant e : gs.enseignants()) modele.addRow(new Object[]{e.getId(), e.getNom(), e.getPrenom(), e.getLogin()});
        }
        @Override void ajouter() { gs.ajouterEnseignant(nom.getText(), prenom.getText(), login.getText(), new String(mdp.getPassword())); vider(); }
        @Override void modifier(int id) { gs.modifierEnseignant(id, nom.getText(), prenom.getText(), login.getText(), new String(mdp.getPassword())); mdp.setText(""); }
        @Override void supprimer(int id) { gs.supprimerEnseignant(id); vider(); }
        @Override void remplir(int id) {
            Enseignant e = gs.enseignant(id);
            if (e == null) return;
            nom.setText(e.getNom()); prenom.setText(e.getPrenom()); login.setText(e.getLogin()); mdp.setText("");
        }
        @Override void vider() { nom.setText(""); prenom.setText(""); login.setText(""); mdp.setText(""); }
    }

    // ------------------------------------------------------------------------------------ Affectations
    static class Affectations extends PanneauCrud {
        private final GestionService gs;
        private final JComboBox<Classe> classe = new JComboBox<>();
        private final JComboBox<Matiere> matiere = new JComboBox<>();
        private final JComboBox<Enseignant> enseignant = new JComboBox<>();

        Affectations(GestionService gs) {
            super("ID", "Classe", "Matière", "Enseignant désigné");
            this.gs = gs;
            champ("Classe", classe); champ("Matière", matiere); champ("Enseignant (vide = non désigné)", enseignant);
            btnAjouter.setText("Définir la matière et l'enseignant");
            btnModifier.setText("Changer l'enseignant de la ligne");
            btnSupprimer.setText("Retirer la matière de la classe");
            rafraichir();
        }
        @Override void rafraichir() {
            charger(classe, gs.classes(), false);
            charger(matiere, gs.matieres(), false);
            charger(enseignant, gs.enseignants(), true);
            modele.setRowCount(0);
            for (Affectation a : gs.affectations()) {
                Enseignant e = gs.enseignant(a.getEnseignantId());
                modele.addRow(new Object[]{a.getId(), gs.classe(a.getClasseId()), gs.matiere(a.getMatiereId()), e == null ? "(non désigné)" : e.getNomComplet()});
            }
        }
        private Integer idEnseignant() { Enseignant e = (Enseignant) enseignant.getSelectedItem(); return e == null ? null : e.getId(); }
        @Override void ajouter() {
            Classe c = (Classe) classe.getSelectedItem();
            Matiere m = (Matiere) matiere.getSelectedItem();
            if (c == null || m == null) throw new AppException("Choisissez une classe et une matière.");
            gs.affecter(c.getId(), m.getId(), idEnseignant());
        }
        @Override void modifier(int id) {
            Affectation a = gs.affectation(id);
            if (a == null) throw new AppException("Affectation introuvable.");
            gs.affecter(a.getClasseId(), a.getMatiereId(), idEnseignant());
        }
        @Override void supprimer(int id) { gs.retirerAffectation(id); }
        @Override void remplir(int id) {
            Affectation a = gs.affectation(id);
            if (a == null) return;
            classe.setSelectedItem(gs.classe(a.getClasseId()));
            matiere.setSelectedItem(gs.matiere(a.getMatiereId()));
            enseignant.setSelectedItem(gs.enseignant(a.getEnseignantId()));
        }
        @Override void vider() { enseignant.setSelectedItem(null); }
    }
}
