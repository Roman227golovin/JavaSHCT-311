package ru.test.ru.rutmiit.iot.report;

import ru.test.ru.rutmiit.iot.analysis.SensorAnalysisResult;
import ru.test.ru.rutmiit.iot.model.SensorStatus;
import ru.test.ru.rutmiit.iot.model.SensorType;
import java.util.Locale;

/** Другой формат представления того же результата анализа. */
public final class DetailedSensorReportBuilder implements SensorJsonReportBuilder {
    private final SensorReportBuilder standard = new SensorReportBuilder();

    @Override
    public String build(SensorAnalysisResult result) {
        return addDetails(standard.build(result), result);
    }

    @Override
    public String buildFromJson(SensorAnalysisResult result, String variant, String total, String valid, String invalid) {
        return addDetails(standard.buildFromJson(result, variant, total, valid, invalid), result);
    }

    private String addDetails(String base, SensorAnalysisResult result) {
        String divider = "============================================================\n";
        StringBuilder text = new StringBuilder(base.substring(0, base.length() - divider.length()));
        text.append('\n');
        text.append("ПОДРОБНЫЙ ОТЧЁТ\n");
        text.append("Алгоритм анализа: ").append(result.isExtended() ? "extended" : "basic").append('\n');
        int count = result.getValidLines();
        text.append("Доли типов среди фактических показаний:\n");
        for (SensorType type : SensorType.values()) {
            text.append(type).append(": ").append(percent(result.getTypeCounts().get(type), count)).append('\n');
        }
        text.append("Доли статусов среди фактических показаний:\n");
        for (SensorStatus status : SensorStatus.values()) {
            text.append(status).append(": ").append(percent(result.getStatusCounts().get(status), count)).append('\n');
        }
        text.append("============================================================\n");
        return text.toString();
    }

    private String percent(int value, int total) {
        return total == 0 ? "нет показаний" : String.format(Locale.ROOT, "%.2f%%", 100.0 * value / total);
    }
}
