package analyzer.http.analysis;

import analyzer.http.model.HTTPResponse;
import java.util.Map;

public final class MethodStatisticsCounter {
    public String mostMethod(Map<HTTPResponse, Integer> counts) {
        HTTPResponse winner = null;
        int highest = 0;

        for (HTTPResponse method : HTTPResponse.values()) {
            int count = counts.getOrDefault(method, 0);
            if (count > highest) {
                highest = count;
                winner = method;
            }
        }
        return winner == null ? "Нет данных" : winner.name();
    }
}
