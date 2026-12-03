package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;
import java.util.HashMap;
import java.util.Map;

public final class HTTPStatusAnalyzer implements AnalyseInterface {
    private final Map<String, Integer> httpStat = new HashMap<>();
    private int goodQuery;
    private int badQuery;

    @Override
    public void analyse(HTTPRecord rec) {
        String status = rec.getStatus();
        httpStat.merge(status, 1, Integer::sum);

        if (status.startsWith("4") || status.startsWith("5")) badQuery++;
        else goodQuery++;
    }

    public Map<String, Integer> getHttpStat() { return Map.copyOf(httpStat); }
    public int getGoodQuery() { return goodQuery; }
    public int getBadQuery() { return badQuery; }
}
