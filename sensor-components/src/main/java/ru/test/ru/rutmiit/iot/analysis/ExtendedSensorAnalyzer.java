package ru.test.ru.rutmiit.iot.analysis;

import analyzer.core.analysis.Analyzer;
import analyzer.core.model.InvalidLine;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import java.util.List;

/** Расширенный алгоритм: исходные расчёты и дополнительная стратегия. */
public final class ExtendedSensorAnalyzer implements Analyzer<SensorReading, SensorAnalysisResult> {
    private final SensorAnalyzer delegate = new SensorAnalyzer(List.of(
            new CountByTypeStrategy(), new CountByStatusStrategy(),
            new ValueStatisticsStrategy(), new ExtendedValueStatisticsStrategy()));

    @Override
    public SensorAnalysisResult analyze(List<SensorReading> records, List<InvalidLine> invalidLines) {
        return delegate.analyze(records, invalidLines);
    }
}
