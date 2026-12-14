package presences.service;

import presences.AppException;
import presences.model.FichePresence;
import presences.model.LignePresence;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Export des fiches en Excel (.xlsx) et en PDF, sans bibliothèque externe :
 * un .xlsx est une archive ZIP de fichiers XML, un PDF est un fichier texte structuré (objets + table xref).
 */
public class ExportService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public String nomFichierConseille(FichePresence f) {
        String brut = "fiche_" + f.getId() + "_" + f.getClasseNom() + "_" + f.getMatiereLibelle() + "_"
                + f.getDateHeure().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        String sansAccent = Normalizer.normalize(brut, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccent.replaceAll("[^A-Za-z0-9_-]+", "_");
    }

    // =====================================================  EXCEL  =====================================================
    public void exporterExcel(FichePresence f, Path destination) {
        try (OutputStream os = Files.newOutputStream(destination); ZipOutputStream zip = new ZipOutputStream(os, StandardCharsets.UTF_8)) {
            entree(zip, "[Content_Types].xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                    <Default Extension="xml" ContentType="application/xml"/>
                    <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                    <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                    <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                    </Types>""");
            entree(zip, "_rels/.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                    </Relationships>""");
            entree(zip, "xl/workbook.xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                    <sheets><sheet name="Fiche" sheetId="1" r:id="rId1"/></sheets>
                    </workbook>""");
            entree(zip, "xl/_rels/workbook.xml.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
                    <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
                    </Relationships>""");
            entree(zip, "xl/styles.xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                    <fonts count="2"><font><sz val="11"/><name val="Calibri"/></font><font><b/><sz val="11"/><name val="Calibri"/></font></fonts>
                    <fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>
                    <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
                    <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
                    <cellXfs count="2"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/><xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/></cellXfs>
                    </styleSheet>""");
            entree(zip, "xl/worksheets/sheet1.xml", feuille(f));
        } catch (IOException e) {
            throw new AppException("Export Excel impossible : " + e.getMessage(), e);
        }
    }

    private static void entree(ZipOutputStream zip, String nom, String contenu) throws IOException {
        zip.putNextEntry(new ZipEntry(nom));
        zip.write(contenu.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String feuille(FichePresence f) {
        StringBuilder x = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                <cols><col min="1" max="1" width="14" customWidth="1"/><col min="2" max="2" width="16" customWidth="1"/>\
                <col min="3" max="4" width="24" customWidth="1"/><col min="5" max="5" width="12" customWidth="1"/></cols><sheetData>""");
        int r = 1;
        ligneTexte(x, r++, "FICHE DE PRÉSENCE", 1, null);
        ligneTexte(x, r++, "Date et heure", 1, f.getDateHeure().format(FMT));
        ligneTexte(x, r++, "Enseignant", 1, f.getEnseignantNom());
        ligneTexte(x, r++, "Classe", 1, f.getClasseNom());
        ligneTexte(x, r++, "Matière", 1, f.getMatiereLibelle());
        ligneTexte(x, r++, "Présents", 1, String.valueOf(f.getNbPresents()));
        ligneTexte(x, r++, "Absents", 1, String.valueOf(f.getNbAbsents()));
        r++;
        x.append("<row r=\"").append(r).append("\">");
        String[] entetes = {"N°", "Matricule", "Nom", "Prénom", "Statut"};
        for (int c = 0; c < entetes.length; c++) cellTexte(x, c, r, entetes[c], 1);
        x.append("</row>");
        r++;
        int n = 1;
        for (LignePresence l : f.getLignes()) {
            x.append("<row r=\"").append(r).append("\"><c r=\"A").append(r).append("\"><v>").append(n++).append("</v></c>");
            cellTexte(x, 1, r, l.matricule(), 0);
            cellTexte(x, 2, r, l.nom(), 0);
            cellTexte(x, 3, r, l.prenom(), 0);
            cellTexte(x, 4, r, l.present() ? "Présent" : "Absent", 0);
            x.append("</row>");
            r++;
        }
        return x.append("</sheetData></worksheet>").toString();
    }

    private static void ligneTexte(StringBuilder x, int r, String a, int styleA, String b) {
        x.append("<row r=\"").append(r).append("\">");
        cellTexte(x, 0, r, a, styleA);
        if (b != null) cellTexte(x, 1, r, b, 0);
        x.append("</row>");
    }

    private static void cellTexte(StringBuilder x, int col, int row, String texte, int style) {
        x.append("<c r=\"").append((char) ('A' + col)).append(row).append("\" t=\"inlineStr\" s=\"").append(style)
                .append("\"><is><t xml:space=\"preserve\">").append(xml(texte)).append("</t></is></c>");
    }

    private static String xml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    // =====================================================  PDF  =====================================================
    private static final int HAUT = 842, MARGE = 50, PAS = 18;

    public void exporterPdf(FichePresence f, Path destination) {
        List<StringBuilder> pages = new ArrayList<>();
        StringBuilder p = nouvellePage(pages);
        texte(p, "F2", 18, MARGE, 790, "FICHE DE PRÉSENCE");
        String[][] infos = {{"Date et heure :", f.getDateHeure().format(FMT)}, {"Enseignant :", f.getEnseignantNom()},
                {"Classe :", f.getClasseNom()}, {"Matière :", f.getMatiereLibelle()},
                {"Effectif :", f.getLignes().size() + " étudiants  (" + f.getNbPresents() + " présents, " + f.getNbAbsents() + " absents)"}};
        int y = 760;
        for (String[] i : infos) {
            texte(p, "F2", 11, MARGE, y, i[0]);
            texte(p, "F1", 11, MARGE + 100, y, i[1]);
            y -= PAS;
        }
        y -= 12;
        y = enTeteTableau(p, y);
        int n = 1;
        for (LignePresence l : f.getLignes()) {
            if (y < 60) {
                p = nouvellePage(pages);
                y = enTeteTableau(p, 790);
            }
            texte(p, "F1", 11, MARGE + 4, y, String.valueOf(n++));
            texte(p, "F1", 11, MARGE + 40, y, l.matricule());
            texte(p, "F1", 11, MARGE + 140, y, l.nom() + " " + l.prenom());
            if (!l.present()) p.append("0.8 0 0 rg\n");
            texte(p, "F2", 11, MARGE + 400, y, l.present() ? "Présent" : "Absent");
            p.append("0 g\n");
            y -= PAS;
        }
        ecrirePdf(pages, destination);
    }

    private static StringBuilder nouvellePage(List<StringBuilder> pages) {
        StringBuilder sb = new StringBuilder();
        pages.add(sb);
        return sb;
    }

    private static int enTeteTableau(StringBuilder p, int y) {
        p.append("0.9 g ").append(MARGE).append(' ').append(y - 5).append(" 495 18 re f 0 g\n");
        texte(p, "F2", 11, MARGE + 4, y, "N°");
        texte(p, "F2", 11, MARGE + 40, y, "Matricule");
        texte(p, "F2", 11, MARGE + 140, y, "Nom et prénom");
        texte(p, "F2", 11, MARGE + 400, y, "Statut");
        return y - PAS - 4;
    }

    private static void texte(StringBuilder sb, String police, int taille, int x, int y, String s) {
        sb.append("BT /").append(police).append(' ').append(taille).append(" Tf ").append(x).append(' ').append(y).append(" Td (")
                .append(s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")).append(") Tj ET\n");
    }

    /** Assemble le fichier PDF : en-tête, objets numérotés, table xref (positions des objets) et trailer. */
    private void ecrirePdf(List<StringBuilder> pages, Path destination) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            List<Integer> positions = new ArrayList<>();
            ecrire(out, "%PDF-1.4\n");
            int nbPages = pages.size();
            StringBuilder kids = new StringBuilder();
            for (int i = 0; i < nbPages; i++) kids.append(5 + 2 * i).append(" 0 R ");
            objet(out, positions, "<< /Type /Catalog /Pages 2 0 R >>");
            objet(out, positions, "<< /Type /Pages /Kids [" + kids + "] /Count " + nbPages + " >>");
            objet(out, positions, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
            objet(out, positions, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
            for (int i = 0; i < nbPages; i++) {
                objet(out, positions, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 " + HAUT + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (6 + 2 * i) + " 0 R >>");
                byte[] flux = pages.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
                positions.add(out.size());
                ecrire(out, (positions.size()) + " 0 obj\n<< /Length " + flux.length + " >>\nstream\n");
                out.write(flux);
                ecrire(out, "endstream\nendobj\n");
            }
            int debutXref = out.size();
            ecrire(out, "xref\n0 " + (positions.size() + 1) + "\n0000000000 65535 f \n");
            for (int pos : positions) ecrire(out, String.format(Locale.ROOT, "%010d 00000 n \n", pos));
            ecrire(out, "trailer\n<< /Size " + (positions.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + debutXref + "\n%%EOF\n");
            Files.write(destination, out.toByteArray());
        } catch (IOException e) {
            throw new AppException("Export PDF impossible : " + e.getMessage(), e);
        }
    }

    private static void objet(ByteArrayOutputStream out, List<Integer> positions, String corps) throws IOException {
        positions.add(out.size());
        ecrire(out, positions.size() + " 0 obj\n" + corps + "\nendobj\n");
    }

    private static void ecrire(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
