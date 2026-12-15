package presences.ui;

import presences.model.Enseignant;
import presences.model.FichePresence;
import presences.model.LignePresence;
import presences.service.AppelService;
import presences.service.ExportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Path;

/** Onglet « Historique » : liste des appels, visualisation d'une fiche, export PDF / Excel. */
class PanneauHistorique extends JPanel {
    private final Enseignant enseignant;
    private final AppelService service;
    private final ExportService export = new ExportService();
    private final DefaultTableModel modele = new DefaultTableModel(new Object[]{"N° fiche", "Date et heure", "Classe", "Matière", "Présents", "Absents"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    PanneauHistorique(Enseignant enseignant, AppelService service) {
        super(new BorderLayout(8, 8));
        this.enseignant = enseignant; this.service = service;
        setBackground(Ui.FOND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        Ui.styliserTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) voir(); }
        });

        JButton voir = new JButton("Visualiser la fiche"), pdf = new JButton("Exporter en PDF"),
                excel = new JButton("Exporter en Excel"), actualiser = new JButton("Actualiser");
        voir.addActionListener(e -> Ui.agir(this, this::voir));
        pdf.addActionListener(e -> Ui.agir(this, () -> exporter(true)));
        excel.addActionListener(e -> Ui.agir(this, () -> exporter(false)));
        actualiser.addActionListener(e -> rafraichir());
        Ui.styliserBouton(voir, true);
        Ui.styliserBouton(pdf, false);
        Ui.styliserBouton(excel, false);
        Ui.styliserBouton(actualiser, false);
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.setBackground(Ui.SURFACE);
        bas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Ui.LIGNE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        bas.add(voir); bas.add(pdf); bas.add(excel); bas.add(actualiser);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        rafraichir();
    }

    final void rafraichir() {
        modele.setRowCount(0);
        for (FichePresence f : service.historique(enseignant.getId()))
            modele.addRow(new Object[]{f.getId(), f.getDateHeure().format(Ui.FMT), f.getClasseNom(), f.getMatiereLibelle(), f.getNbPresents(), f.getNbAbsents()});
    }

    private FichePresence selection() {
        int r = table.getSelectedRow();
        if (r < 0) { Ui.info(this, "Sélectionnez d'abord une fiche dans l'historique."); return null; }
        return service.fiche(enseignant.getId(), (Integer) modele.getValueAt(table.convertRowIndexToModel(r), 0));
    }

    private void voir() {
        FichePresence f = selection();
        if (f == null) return;
        DefaultTableModel m = new DefaultTableModel(new Object[]{"N°", "Matricule", "Nom", "Prénom", "Statut"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        int n = 1;
        for (LignePresence l : f.getLignes()) m.addRow(new Object[]{n++, l.matricule(), l.nom(), l.prenom(), l.present() ? "Présent" : "Absent"});
        JLabel entete = new JLabel("<html>Date et heure : <b>" + f.getDateHeure().format(Ui.FMT) + "</b><br>Enseignant : <b>" + f.getEnseignantNom()
                + "</b><br>Classe : <b>" + f.getClasseNom() + "</b> &nbsp; Matière : <b>" + f.getMatiereLibelle()
                + "</b><br>Présents : <b>" + f.getNbPresents() + "</b> &nbsp; Absents : <b>" + f.getNbAbsents() + "</b></html>");
        entete.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Fiche de présence n° " + f.getId(), Dialog.ModalityType.APPLICATION_MODAL);
        d.add(entete, BorderLayout.NORTH);
        JTable detail = new JTable(m);
        Ui.styliserTable(detail);
        d.add(new JScrollPane(detail), BorderLayout.CENTER);
        d.setSize(760, 540);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private void exporter(boolean pdf) {
        FichePresence f = selection();
        if (f == null) return;
        String ext = pdf ? ".pdf" : ".xlsx";
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(export.nomFichierConseille(f) + ext));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path chemin = fc.getSelectedFile().toPath();
        if (!chemin.toString().toLowerCase().endsWith(ext)) chemin = Path.of(chemin + ext);
        if (pdf) export.exporterPdf(f, chemin); else export.exporterExcel(f, chemin);
        Ui.info(this, "Fiche exportée :\n" + chemin);
    }
}
