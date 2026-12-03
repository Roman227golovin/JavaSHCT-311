package analyzer.core.storage;

import java.io.IOException;
import java.nio.file.Path;

public interface ReportStorage<R> {
    void save(R report, Path path) throws IOException;
    R load(Path path) throws IOException, ClassNotFoundException;
}
