package analyzer.core.storage;

import analyzer.core.model.ParsedResult;
import java.io.IOException;
import java.nio.file.Path;

public interface ResultWriter<T> {
    void write(ParsedResult<T> parsed, Path path) throws IOException;
}
