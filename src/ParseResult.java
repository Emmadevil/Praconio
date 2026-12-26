import java.util.Optional;

public record ParseResult(Optional<LogEntry> entry, Optional<String> error) {

    public static ParseResult success(LogEntry logEntry) {
        return new ParseResult(Optional.of(logEntry), Optional.empty());
    }
    public static ParseResult error(String error) {
        return new ParseResult(Optional.empty(), Optional.of(error));
    }
}
