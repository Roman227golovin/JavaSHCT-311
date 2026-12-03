package analyzer.core.model;

import java.io.Serializable;

public record InvalidLine(int lineNumber, String line, String reason) implements Serializable {
    private static final long serialVersionUID = 1L;
}
