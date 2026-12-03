package analyzer.core.storage;

import java.io.Serializable;
import java.util.Objects;

public record SavedReport<R extends Serializable>(R analysisResult, String renderedText)
        implements Serializable {
    private static final long serialVersionUID = 1L;
    public SavedReport {
        Objects.requireNonNull(analysisResult, "analysisResult");
        Objects.requireNonNull(renderedText, "renderedText");
    }
}
