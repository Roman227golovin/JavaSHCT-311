package analyzer.http.analysis;

import java.util.LinkedHashMap;
import java.util.Map;

public final class HTTPStatisticCounter {
    public Map<String, Integer> sortedStatuses(Map<String, Integer> source) {
        Map<String, Integer> sorted = new LinkedHashMap<>();
        source.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }
}
