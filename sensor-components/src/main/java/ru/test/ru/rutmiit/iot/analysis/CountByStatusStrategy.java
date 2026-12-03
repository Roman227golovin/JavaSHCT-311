package ru.test.ru.rutmiit.iot.analysis;

import java.util.List;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorStatus;

public final class CountByStatusStrategy implements AnalysisStrategy {
    @Override
    public void analyze(List<SensorReading> readings, SensorAnalysisResult.Builder result) {
        for (SensorStatus status : SensorStatus.values()) result.statusCounts.put(status, 0);
        for (SensorReading reading : readings) result.statusCounts.merge(reading.getStatus(), 1, Integer::sum);
    }
}
