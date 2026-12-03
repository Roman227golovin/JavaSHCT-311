package analyzer.core.analysis;

import analyzer.core.model.InvalidLine;
import java.util.List;

@FunctionalInterface
public interface Analyzer<T, R> {
    R analyze(List<T> records, List<InvalidLine> invalidLines);
}
