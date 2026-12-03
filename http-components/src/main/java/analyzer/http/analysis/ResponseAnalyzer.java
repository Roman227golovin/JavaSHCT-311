package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;
import analyzer.http.model.HTTPResponse;
import java.util.EnumMap;
import java.util.Map;

public final class ResponseAnalyzer implements AnalyseInterface {
    private final Map<HTTPResponse, Integer> counts = new EnumMap<>(HTTPResponse.class);
    public ResponseAnalyzer() {
        for (HTTPResponse method : HTTPResponse.values()) counts.put(method, 0);
    }

    @Override
    public void analyse(HTTPRecord rec) {
        counts.merge(rec.getResponse(), 1, Integer::sum);
    }

    public Map<HTTPResponse, Integer> getRespCount() { return Map.copyOf(counts); }
}
