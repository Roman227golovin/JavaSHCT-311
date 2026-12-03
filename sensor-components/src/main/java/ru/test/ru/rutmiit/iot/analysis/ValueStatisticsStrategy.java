package ru.test.ru.rutmiit.iot.analysis;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorType;

/** Среднее, минимум и максимум считаются отдельно для каждого типа. */
public final class ValueStatisticsStrategy implements AnalysisStrategy {
    @Override
    public void analyze(List<SensorReading> readings, SensorAnalysisResult.Builder result) {
        Map<SensorType, BigDecimal> sums = new EnumMap<>(SensorType.class);
        Map<SensorType, Integer> counts = new EnumMap<>(SensorType.class);
        for (SensorReading reading : readings) {
            SensorType type = reading.getType();
            // BigDecimal не переполняется при сложении больших конечных double.
            sums.merge(type, BigDecimal.valueOf(reading.getValue()), BigDecimal::add);
            counts.merge(type, 1, Integer::sum);
            result.minimums.merge(type, reading.getValue(), Math::min);
            result.maximums.merge(type, reading.getValue(), Math::max);
        }
        for (SensorType type : sums.keySet()) {
            double average = sums.get(type)
                    .divide(BigDecimal.valueOf(counts.get(type)), MathContext.DECIMAL128).doubleValue();
            result.averages.put(type, average);
        }
    }
}
