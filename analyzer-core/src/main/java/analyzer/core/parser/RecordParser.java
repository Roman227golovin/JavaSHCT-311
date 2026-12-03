package analyzer.core.parser;

@FunctionalInterface
public interface RecordParser<T> {
    T parse(String line) throws ParseException;
}
