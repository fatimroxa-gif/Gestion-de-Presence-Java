package presences.model;

import java.io.Serializable;

/** Ligne figée d'une fiche : copie de l'identité de l'étudiant et de son statut au moment de l'appel. */
public record LignePresence(String matricule, String nom, String prenom, boolean present) implements Serializable { }
