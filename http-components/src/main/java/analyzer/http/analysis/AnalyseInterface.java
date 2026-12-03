package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;

@FunctionalInterface
public interface AnalyseInterface {
    void analyse(HTTPRecord record);
}
