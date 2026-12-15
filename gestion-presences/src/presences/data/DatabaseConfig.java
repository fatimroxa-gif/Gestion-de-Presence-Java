package presences.data;

/** Paramètres de connexion MySQL, configurables depuis l'environnement. */
public final class DatabaseConfig {
    private DatabaseConfig() { }

    public static String url() {
        return env("PRESENCES_DB_URL",
                "jdbc:mysql://localhost:3306/gestion_presences?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC");
    }

    public static String user() { return env("PRESENCES_DB_USER", "root"); }
    public static String password() { return env("PRESENCES_DB_PASSWORD", ""); }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
