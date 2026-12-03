package ru.test.ru.rutmiit.iot.analysis;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import analyzer.core.model.InvalidLine;
import ru.test.ru.rutmiit.iot.model.SensorStatus;
import ru.test.ru.rutmiit.iot.model.SensorType;

/** Готовый отчёт: уже посчитанная статистика. Сохраняется в .ser. */
public final class SensorAnalysisResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String variant = "IoT-датчики";
    private final int validLines;
    private final List<InvalidLine> invalidRecords;
    private final Map<SensorType, Integer> typeCounts;
    private final Map<SensorStatus, Integer> statusCounts;
    private final Map<SensorType, Double> averages;
    private final Map<SensorType, Double> minimums;
    private final Map<SensorType, Double> maximums;
    private final boolean extended;
    private final Map<SensorType, BigDecimal> medians;
    private final Map<SensorType, BigDecimal> ranges;

    private SensorAnalysisResult(Builder b) {
        validLines = b.validLines;
        invalidRecords = List.copyOf(b.invalidRecords);
        typeCounts = Map.copyOf(b.typeCounts);
        statusCounts = Map.copyOf(b.statusCounts);
        averages = Map.copyOf(b.averages);
        minimums = Map.copyOf(b.minimums);
        maximums = Map.copyOf(b.maximums);
        extended = b.extended;
        medians = Map.copyOf(b.medians);
        ranges = Map.copyOf(b.ranges);
    }

    public String getVariant() { return variant; }
    public int getTotalLines() { return validLines + invalidRecords.size(); }
    public int getValidLines() { return validLines; }
    public int getInvalidLines() { return invalidRecords.size(); }
    public List<InvalidLine> getInvalidRecords() { return invalidRecords; }
    public Map<SensorType, Integer> getTypeCounts() { return typeCounts; }
    public Map<SensorStatus, Integer> getStatusCounts() { return statusCounts; }
    public Map<SensorType, Double> getAverages() { return averages; }
    public Map<SensorType, Double> getMinimums() { return minimums; }
    public Map<SensorType, Double> getMaximums() { return maximums; }

    public boolean isExtended() { return extended; }
    public Map<SensorType, BigDecimal> getMedians() { return medians; }
    public Map<SensorType, BigDecimal> getRanges() { return ranges; }

    /** Стратегии заполняют накопитель; build() создаёт неизменяемый результат. */
    public static final class Builder {
        private final int validLines;
        private final List<InvalidLine> invalidRecords;
        final Map<SensorType, Integer> typeCounts = new EnumMap<>(SensorType.class);
        final Map<SensorStatus, Integer> statusCounts = new EnumMap<>(SensorStatus.class);
        final Map<SensorType, Double> averages = new EnumMap<>(SensorType.class);
        final Map<SensorType, Double> minimums = new EnumMap<>(SensorType.class);
        final Map<SensorType, Double> maximums = new EnumMap<>(SensorType.class);

        boolean extended;
        final Map<SensorType, BigDecimal> medians = new EnumMap<>(SensorType.class);
        final Map<SensorType, BigDecimal> ranges = new EnumMap<>(SensorType.class);

        Builder(int validLines, List<InvalidLine> invalidRecords) {
            this.validLines = validLines;
            this.invalidRecords = List.copyOf(invalidRecords);
        }

        SensorAnalysisResult build() { return new SensorAnalysisResult(this); }
    }
}
