package presences.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Écran type « tableau + formulaire + Ajouter / Modifier / Supprimer » réutilisé par chaque onglet d'administration. */
abstract class PanneauCrud extends JPanel {
    protected final DefaultTableModel modele;
    protected final JTable table;
    protected final JPanel formulaire = new JPanel(new GridLayout(0, 2, 6, 6));
    protected final JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
    protected final JButton btnAjouter = new JButton("Ajouter");
    protected final JButton btnModifier = new JButton("Modifier");
    protected final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnVider = new JButton("Vider le formulaire");

    PanneauCrud(String... colonnes) {
        super(new BorderLayout(8, 8));
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        modele = new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modele);
        Ui.styliserTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            Integer id = idSelectionne();
            if (id != null) remplir(id);
        });

        btnAjouter.addActionListener(e -> Ui.agir(this, () -> { ajouter(); rafraichir(); }));
        btnModifier.addActionListener(e -> avecSelection(id -> { modifier(id); rafraichir(); }));
        btnSupprimer.addActionListener(e -> avecSelection(id -> {
            if (Ui.confirmer(this, "Confirmer la suppression ?")) { supprimer(id); rafraichir(); }
        }));
        btnVider.addActionListener(e -> { table.clearSelection(); vider(); });
        Ui.styliserBouton(btnAjouter, true);
        Ui.styliserBouton(btnModifier, false);
        Ui.styliserBoutonDanger(btnSupprimer);
        Ui.styliserBouton(btnVider, false);
        boutons.add(btnAjouter); boutons.add(btnModifier); boutons.add(btnSupprimer); boutons.add(btnVider);

        JPanel bas = new JPanel(new BorderLayout(6, 6));
        bas.setBackground(Ui.SURFACE);
        bas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Ui.LIGNE),
                BorderFactory.createEmptyBorder(12, 14, 8, 14)));
        formulaire.setBackground(Ui.SURFACE);
        formulaire.setBorder(BorderFactory.createEmptyBorder(2, 2, 10, 2));
        boutons.setBackground(Ui.SURFACE);
        boutons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.LIGNE));
        JPanel formulaireCentre = new JPanel(new GridBagLayout());
        formulaireCentre.setBackground(Ui.SURFACE);
        formulaireCentre.add(formulaire);
        bas.add(formulaireCentre, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
    }

    private void avecSelection(java.util.function.Consumer<Integer> action) {
        Integer id = idSelectionne();
        if (id == null) { Ui.info(this, "Sélectionnez d'abord une ligne dans le tableau."); return; }
        Ui.agir(this, () -> action.accept(id));
    }

    /** L'identifiant est toujours dans la première colonne. */
    protected Integer idSelectionne() {
        int r = table.getSelectedRow();
        return r < 0 ? null : (Integer) modele.getValueAt(table.convertRowIndexToModel(r), 0);
    }

    protected void champ(String libelle, JComponent composant) {
        composant.setPreferredSize(new Dimension(240, 36));
        JLabel etiquette = new JLabel(libelle);
        etiquette.setForeground(Ui.ENCRE);
        etiquette.setFont(etiquette.getFont().deriveFont(Font.BOLD, 13f));
        formulaire.add(etiquette);
        formulaire.add(composant);
    }

    /** Place les libellés au-dessus de leurs champs, en colonnes sur une même rangée. */
    protected void champEnColonnes(String libelle, JComponent composant, int colonne) {
        composant.setPreferredSize(new Dimension(220, 36));
        JLabel etiquette = new JLabel(libelle);
        etiquette.setForeground(Ui.ENCRE);
        etiquette.setFont(etiquette.getFont().deriveFont(Font.BOLD, 13f));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = colonne;
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridy = 0;
        formulaire.add(etiquette, c);
        c.gridy = 1;
        formulaire.add(composant, c);
    }

    abstract void rafraichir();
    abstract void ajouter();
    abstract void modifier(int id);
    abstract void supprimer(int id);
    abstract void remplir(int id);
    abstract void vider();
}
