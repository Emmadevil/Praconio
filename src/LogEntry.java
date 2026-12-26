import java.time.Instant;

public record LogEntry(Instant timestamp, String user, Action action, long durationMs) {
    public LogEntry{
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp ne peut pas être vide");
        }
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("Le nom d'utilisateur ne peut pas etre vide");
        }
        if (action == null) {
            throw new IllegalArgumentException("Action est obligatoire");
        }
        if (durationMs < 0) {
            throw new IllegalArgumentException("La durée ne doit pas être négative");
        }
    }

}
