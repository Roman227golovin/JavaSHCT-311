package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;
import java.util.HashMap;
import java.util.Map;

public final class EndpointAnalyzer implements AnalyseInterface {
    private final Map<String, Integer> counts = new HashMap<>();

    @Override
    public void analyse(HTTPRecord rec) {
        counts.merge(rec.getEndpoint(), 1, Integer::sum);
    }

    public Map<String, Integer> getEndpointCounts() {
        return Map.copyOf(counts);
    }

    public String getPopularEndpoint() {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .findFirst().orElse("Нет данных");
    }
}
