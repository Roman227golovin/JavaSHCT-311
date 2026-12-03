package ru.test.ru.rutmiit.iot.analysis;

import java.util.List;
import analyzer.core.model.InvalidLine;
import ru.test.ru.rutmiit.iot.model.SensorReading;

public final class SensorAnalyzer implements analyzer.core.analysis.Analyzer<SensorReading, SensorAnalysisResult> {
    private final List<AnalysisStrategy> strategies;

    public SensorAnalyzer() {
        this(List.of(new CountByTypeStrategy(), new CountByStatusStrategy(), new ValueStatisticsStrategy()));
    }

    SensorAnalyzer(List<AnalysisStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }

    public SensorAnalysisResult analyze(List<SensorReading> readings) {
        return analyze(readings, List.of());
    }

    @Override
    public SensorAnalysisResult analyze(List<SensorReading> readings, List<InvalidLine> invalidLines) {
        SensorAnalysisResult.Builder result = new SensorAnalysisResult.Builder(readings.size(), invalidLines);
        for (AnalysisStrategy strategy : strategies) strategy.analyze(readings, result);
        return result.build();
    }
}
