package analyzer.core.parser;

public final class ParseException extends IllegalArgumentException {
    public ParseException(String message) { super(message); }
    public ParseException(String message, Throwable cause) { super(message, cause); }
}
