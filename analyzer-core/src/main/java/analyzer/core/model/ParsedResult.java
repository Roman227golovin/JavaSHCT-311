package analyzer.core.model;

import java.util.List;

public record ParsedResult<T>(List<T> records, List<InvalidLine> invalidLines, int totalLines) {
    public ParsedResult {
        records = List.copyOf(records);
        invalidLines = List.copyOf(invalidLines);
        if (totalLines != records.size() + invalidLines.size()) {
            throw new IllegalArgumentException("Total line count does not match parsed records");
        }
    }

    public int validLines() { return records.size(); }
    public int invalidCount() { return invalidLines.size(); }
}
