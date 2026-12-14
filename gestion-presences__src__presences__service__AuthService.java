package presences.service;

import presences.AppException;
import presences.data.Depot;
import presences.model.Utilisateur;

public class AuthService {
    private final Depot depot;
    public AuthService(Depot depot) { this.depot = depot; }

    /** Retourne l'utilisateur dont les identifiants sont corrects, sinon lève une AppException. */
    public Utilisateur connecter(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty())
            throw new AppException("Saisissez l'identifiant et le mot de passe.");
        return depot.base().utilisateurs.stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login.trim()) && u.verifierMotDePasse(motDePasse))
                .findFirst()
                .orElseThrow(() -> new AppException("Identifiant ou mot de passe incorrect."));
    }
}
