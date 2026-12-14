package presences.data;

import presences.model.*;

/** Jeu de données de test, créé au premier lancement. */
final class DonneesDemo {
    private DonneesDemo() { }

    static void remplir(Base b) {
        b.utilisateurs.add(new Administrateur(b.nouvelId(), "Admin", "Système", "admin", "admin123"));
        Enseignant kouame = new Enseignant(b.nouvelId(), "Kouamé", "Yao", "kouame", "prof123");
        Enseignant traore = new Enseignant(b.nouvelId(), "Traoré", "Awa", "traore", "prof123");
        b.utilisateurs.add(kouame);
        b.utilisateurs.add(traore);

        Classe l3 = new Classe(b.nouvelId(), "L3 DASI");
        Classe l2 = new Classe(b.nouvelId(), "L2 Informatique");
        b.classes.add(l3);
        b.classes.add(l2);

        Matiere mJava = new Matiere(b.nouvelId(), "Java");
        Matiere mUml = new Matiere(b.nouvelId(), "UML");
        Matiere mBd = new Matiere(b.nouvelId(), "Base de données");
        Matiere mReseaux = new Matiere(b.nouvelId(), "Réseaux");
        b.matieres.addAll(java.util.List.of(mJava, mUml, mBd, mReseaux));

        String[][] l3Etudiants = {{"Koné", "Ibrahim"}, {"Traoré", "Mariam"}, {"Yao", "Kouadio"}, {"Bamba", "Fatoumata"},
                {"Ouattara", "Seydou"}, {"Coulibaly", "Aïcha"}, {"N'Guessan", "Marc"}, {"Kouassi", "Esther"}};
        String[][] l2Etudiants = {{"Diabaté", "Souleymane"}, {"Soro", "Nadège"}, {"Gnagne", "Rodrigue"},
                {"Tano", "Prisca"}, {"Dosso", "Karim"}, {"Zadi", "Léa"}};
        int n = 1;
        for (String[] e : l3Etudiants) b.etudiants.add(new Etudiant(b.nouvelId(), String.format("DASI-%03d", n++), e[0], e[1], l3.getId()));
        n = 1;
        for (String[] e : l2Etudiants) b.etudiants.add(new Etudiant(b.nouvelId(), String.format("INFO-%03d", n++), e[0], e[1], l2.getId()));

        b.affectations.add(new Affectation(b.nouvelId(), l3.getId(), mJava.getId(), kouame.getId()));
        b.affectations.add(new Affectation(b.nouvelId(), l3.getId(), mUml.getId(), traore.getId()));
        b.affectations.add(new Affectation(b.nouvelId(), l3.getId(), mBd.getId(), kouame.getId()));
        b.affectations.add(new Affectation(b.nouvelId(), l2.getId(), mJava.getId(), traore.getId()));
        b.affectations.add(new Affectation(b.nouvelId(), l2.getId(), mReseaux.getId(), kouame.getId()));
    }

}
