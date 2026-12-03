package ru.test.ru.rutmiit.iot.report;

import ru.test.ru.rutmiit.iot.analysis.SensorAnalysisResult;
import analyzer.core.model.InvalidLine;
import ru.test.ru.rutmiit.iot.model.SensorStatus;
import ru.test.ru.rutmiit.iot.model.SensorType;

/** Читаемый отчёт: формат для .ser и для просмотра содержимого JSON. */
public final class SensorReportBuilder implements SensorJsonReportBuilder {

    /** Стандартный отчёт: все числа берутся из сериализованного/вычисленного результата. */
    @Override
    public String build(SensorAnalysisResult result) {
        return format(result,
                result.getVariant(),
                String.valueOf(result.getTotalLines()),
                String.valueOf(result.getValidLines()),
                String.valueOf(result.getInvalidLines()),
                false);
    }

    /**
     * Представление JSON: значения метаданных отображаем ДОСЛОВНО, без проверки
     * или корректировки по размерам массивов. Статистика вычислена для отображения
     * по массиву records; сам JSON при этом не изменяется.
     */
    @Override
    public String buildFromJson(SensorAnalysisResult recordsStatistics,
                                String variant, String totalLines,
                                String validLines, String invalidLines) {
        return format(recordsStatistics, variant, totalLines, validLines, invalidLines, true);
    }

    private String format(SensorAnalysisResult result, String variant,
                          String totalLines, String validLines, String invalidLines,
                          boolean jsonView) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("ОТЧЁТ: ВАРИАНТ 15 — ").append(variant).append('\n');
        sb.append("============================================================\n");
        sb.append("Всего строк: ").append(totalLines).append('\n');
        sb.append("Корректных записей: ").append(validLines).append('\n');
        sb.append("Некорректных строк: ").append(invalidLines).append('\n');
        sb.append("\nПоказания по типам:\n");
        for (SensorType type : SensorType.values())
            sb.append(type).append(": ").append(result.getTypeCounts().get(type)).append('\n');
        sb.append("\nПоказания по статусам:\n");
        for (SensorStatus status : SensorStatus.values())
            sb.append(status).append(": ").append(result.getStatusCounts().get(status)).append('\n');
        sb.append("\nЗначения датчиков:\n");
        for (SensorType type : SensorType.values()) {
            String unit = switch (type) {
                case TEMPERATURE -> "C";
                case HUMIDITY -> "percent";
                case PRESSURE -> "hPa";
            };
            sb.append(type).append(" [").append(unit).append("]\n");
            if (result.getTypeCounts().get(type) == 0) {
                sb.append("  Нет показаний\n");
            } else {
                sb.append("  Среднее: ").append(result.getAverages().get(type)).append('\n');
                sb.append("  Минимум: ").append(result.getMinimums().get(type)).append('\n');
                sb.append("  Максимум: ").append(result.getMaximums().get(type)).append('\n');
                if (result.isExtended()) {
                    sb.append("  Медиана: ").append(result.getMedians().get(type)).append('\n');
                    sb.append("  Размах: ").append(result.getRanges().get(type)).append('\n');
                }
            }
        }
        sb.append("\nПроблемные строки:\n");
        if (result.getInvalidRecords().isEmpty()) {
            if (jsonView && !"0".equals(invalidLines)) {
                // Число из JSON не меняем. При пустом массиве не придумываем строки ошибок.
                sb.append("Список invalidRecords пуст: детали ошибок в JSON не приведены.\n");
            } else {
                sb.append("Некорректных строк нет.\n");
            }
        }
        for (InvalidLine invalid : result.getInvalidRecords()) {
            sb.append("Строка ").append(invalid.lineNumber()).append(": ").append(invalid.line()).append('\n');
            sb.append("Причина: ").append(invalid.reason()).append('\n');
        }
        sb.append("============================================================\n");
        return sb.toString();
    }
}
