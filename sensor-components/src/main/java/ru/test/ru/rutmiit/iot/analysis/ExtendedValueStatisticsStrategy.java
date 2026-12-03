package ru.test.ru.rutmiit.iot.analysis;

import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Медиана и размах отдельно для каждого типа датчика. */
public final class ExtendedValueStatisticsStrategy implements AnalysisStrategy {
    @Override
    public void analyze(List<SensorReading> readings, SensorAnalysisResult.Builder result) {
        result.extended = true;
        Map<SensorType, List<BigDecimal>> groups = new EnumMap<>(SensorType.class);
        for (SensorReading reading : readings) {
            groups.computeIfAbsent(reading.getType(), key -> new ArrayList<>())
                  .add(BigDecimal.valueOf(reading.getValue()));
        }
        for (var entry : groups.entrySet()) {
            List<BigDecimal> values = entry.getValue();
            values.sort(BigDecimal::compareTo);
            int n = values.size();
            BigDecimal median = n % 2 == 1 ? values.get(n / 2)
                    : values.get(n / 2 - 1).add(values.get(n / 2)).divide(BigDecimal.valueOf(2));
            result.medians.put(entry.getKey(), median);
            result.ranges.put(entry.getKey(), values.get(n - 1).subtract(values.get(0)));
        }
    }
}
