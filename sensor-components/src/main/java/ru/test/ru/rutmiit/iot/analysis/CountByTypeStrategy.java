package ru.test.ru.rutmiit.iot.analysis;

import java.util.List;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorType;

public final class CountByTypeStrategy implements AnalysisStrategy {
    @Override
    public void analyze(List<SensorReading> readings, SensorAnalysisResult.Builder result) {
        for (SensorType type : SensorType.values()) result.typeCounts.put(type, 0);
        for (SensorReading reading : readings) result.typeCounts.merge(reading.getType(), 1, Integer::sum);
    }
}
