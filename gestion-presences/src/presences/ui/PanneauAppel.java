package presences.ui;

import presences.model.Enseignant;
import presences.model.Etudiant;
import presences.model.FichePresence;
import presences.service.AppelService;
import presences.service.AppelService.CoursVue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Onglet « Faire l'appel » : choix de la classe et de la matière, cases à cocher, validation. */
class PanneauAppel extends JPanel {
    private final Enseignant enseignant;
    private final AppelService service;
    private final Runnable apresEnregistrement;
    private final JComboBox<CoursVue> cours = new JComboBox<>();
    private final JLabel compteur = new JLabel(" ");
    private final DefaultTableModel modele = new DefaultTableModel(new Object[]{"Présent", "Matricule", "Nom", "Prénom", "ID"}, 0) {
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : c == 4 ? Integer.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
    };
    private final JTable table = new JTable(modele);

    PanneauAppel(Enseignant enseignant, AppelService service, Runnable apresEnregistrement) {
        super(new BorderLayout(8, 8));
        this.enseignant = enseignant; this.service = service; this.apresEnregistrement = apresEnregistrement;
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        Ui.styliserTable(table);
        table.removeColumn(table.getColumnModel().getColumn(4));   // l'ID reste dans le modèle mais n'est pas affiché
        table.getColumnModel().getColumn(0).setMaxWidth(80);

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.setBackground(Ui.SURFACE);
        haut.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Ui.LIGNE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        haut.add(new JLabel("Classe et matière :"));
        haut.add(cours);
        JButton actualiser = new JButton("Actualiser");
        Ui.styliserBouton(actualiser, false);
        actualiser.addActionListener(e -> recharger());
        haut.add(actualiser);

        JButton tout = new JButton("Tout cocher"), rien = new JButton("Tout décocher"), valider = new JButton("Valider et enregistrer la fiche");
        Ui.styliserBouton(tout, false);
        Ui.styliserBouton(rien, false);
        Ui.styliserBouton(valider, true);
        tout.addActionListener(e -> cocherTout(true));
        rien.addActionListener(e -> cocherTout(false));
        valider.addActionListener(e -> Ui.agir(this, this::valider));
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.setBackground(Ui.SURFACE);
        bas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Ui.LIGNE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        bas.add(tout); bas.add(rien); bas.add(valider); bas.add(compteur);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        modele.addTableModelListener(e -> majCompteur());
        cours.addActionListener(e -> chargerListe());
        recharger();
    }

    /** Recharge la liste des cours attribués à l'enseignant (et les étudiants du cours sélectionné). */
    final void recharger() {
        CoursVue ancien = (CoursVue) cours.getSelectedItem();
        List<CoursVue> mesCours = service.mesCours(enseignant.getId());
        cours.setModel(new DefaultComboBoxModel<>(mesCours.toArray(new CoursVue[0])));
        if (ancien != null) mesCours.stream().filter(c -> c.affectationId() == ancien.affectationId()).findFirst().ifPresent(cours::setSelectedItem);
        chargerListe();
    }

    private void chargerListe() {
        modele.setRowCount(0);
        CoursVue c = (CoursVue) cours.getSelectedItem();
        if (c == null) { compteur.setText("Aucun cours ne vous est attribué."); return; }
        for (Etudiant e : service.etudiantsDuCours(enseignant.getId(), c.affectationId()))
            modele.addRow(new Object[]{Boolean.FALSE, e.getMatricule(), e.getNom(), e.getPrenom(), e.getId()});
        majCompteur();
    }

    private void cocherTout(boolean valeur) {
        for (int i = 0; i < modele.getRowCount(); i++) modele.setValueAt(valeur, i, 0);
    }

    private void majCompteur() {
        int total = modele.getRowCount(), presents = 0;
        for (int i = 0; i < total; i++) if (Boolean.TRUE.equals(modele.getValueAt(i, 0))) presents++;
        compteur.setText("   Présents : " + presents + "   Absents : " + (total - presents) + "   Total : " + total);
    }

    private void valider() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        CoursVue c = (CoursVue) cours.getSelectedItem();
        if (c == null || modele.getRowCount() == 0) { Ui.info(this, "Aucun étudiant à appeler."); return; }
        Set<Integer> presents = new HashSet<>();
        for (int i = 0; i < modele.getRowCount(); i++)
            if (Boolean.TRUE.equals(modele.getValueAt(i, 0))) presents.add((Integer) modele.getValueAt(i, 4));
        int absents = modele.getRowCount() - presents.size();
        if (!Ui.confirmer(this, c + "\n" + presents.size() + " présent(s), " + absents + " absent(s) (les étudiants non cochés).\nValider et enregistrer la fiche ?")) return;
        FichePresence f = service.enregistrerAppel(enseignant.getId(), c.affectationId(), presents);
        Ui.info(this, "Fiche n° " + f.getId() + " enregistrée le " + f.getDateHeure().format(Ui.FMT) + ".");
        chargerListe();
        apresEnregistrement.run();
    }
}
