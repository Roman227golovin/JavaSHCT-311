package analyzer.http.analysis;

import analyzer.core.model.InvalidLine;
import analyzer.http.model.HTTPRecord;
import analyzer.http.model.HTTPResponse;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record HttpAnalysisResult(
        String analysisMode,
        int totalLines, int validLines, int invalidLines,
        Map<HTTPResponse, Integer> methodCounts,
        Map<String, Integer> statusCounts,
        Map<String, Integer> endpointCounts,
        String popularMethod, String popularEndpoint,
        int goodRequests, int badRequests,
        int goodPercent, int badPercent,
        double averageMs, int minMs, int maxMs,
        HTTPRecord fastest, HTTPRecord slowest,
        Integer percentile95Ms, Integer over200MsCount,
        List<InvalidLine> invalidRecords ) implements Serializable {
    private static final long serialVersionUID = 1L;

    public HttpAnalysisResult {
        methodCounts = Collections.unmodifiableMap(new LinkedHashMap<>(methodCounts));
        statusCounts = Collections.unmodifiableMap(new LinkedHashMap<>(statusCounts));
        endpointCounts = Collections.unmodifiableMap(new LinkedHashMap<>(endpointCounts));
        invalidRecords = List.copyOf(invalidRecords);
    }
}
