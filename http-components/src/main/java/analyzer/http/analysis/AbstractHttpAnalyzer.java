package analyzer.http.analysis;

import analyzer.core.analysis.Analyzer;
import analyzer.core.model.InvalidLine;
import analyzer.http.model.HTTPRecord;
import analyzer.http.model.HTTPResponse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractHttpAnalyzer implements Analyzer<HTTPRecord, HttpAnalysisResult> {
    protected record Insights(Integer p95, Integer over200) {}
    protected abstract Insights performanceInsights(List<HTTPRecord> records);
    protected abstract String mode();

    @Override
    public final HttpAnalysisResult analyze(List<HTTPRecord> records, List<InvalidLine> invalidLines) {
        EndpointAnalyzer endpoint = new EndpointAnalyzer();
        HTTPStatusAnalyzer status = new HTTPStatusAnalyzer();
        ResponseAnalyzer response = new ResponseAnalyzer();
        MSRequestsAnalyzer speed = new MSRequestsAnalyzer();
        AverageMSCounter average = new AverageMSCounter();

        List<AnalyseInterface> stages = List.of(endpoint, status, response, speed);
        for (HTTPRecord record : records) {
            for (AnalyseInterface stage : stages) stage.analyse(record);
            average.addTime(record.getMs());
        }

        Map<HTTPResponse, Integer> methods = response.getRespCount();
        Map<String, Integer> statuses = new HTTPStatisticCounter().sortedStatuses(status.getHttpStat());
        Map<String, Integer> endpoints = endpoint.getEndpointCounts();

        Map<String, Integer> sortedEndpoints = new LinkedHashMap<>();
        endpoints.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> sortedEndpoints.put(e.getKey(), e.getValue()));

        int validCount = records.size();
        int good = status.getGoodQuery();
        int bad = status.getBadQuery();
        int goodPercent = validCount == 0 ? 0 : good * 100 / validCount;
        int badPercent = validCount == 0 ? 0 : 100 - goodPercent;
        Insights extra = performanceInsights(records);

        return new HttpAnalysisResult(
                mode(), validCount + invalidLines.size(), validCount, invalidLines.size(),
                methods, statuses, sortedEndpoints,
                new MethodStatisticsCounter().mostMethod(methods), endpoint.getPopularEndpoint(),
                good, bad, goodPercent, badPercent,
                average.averageMs(), speed.getMinMs(), speed.getMaxMs(),
                speed.getFastest(), speed.getSlowest(),
                extra.p95(), extra.over200(), invalidLines
        );
    }
}
