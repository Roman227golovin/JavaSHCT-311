package ru.test.ru.rutmiit.iot.report;

import analyzer.core.report.ReportBuilder;
import ru.test.ru.rutmiit.iot.analysis.SensorAnalysisResult;

/** Формат IoT-отчёта также умеет показывать метаданные сохранённого JSON. */
public interface SensorJsonReportBuilder extends ReportBuilder<SensorAnalysisResult> {
    String buildFromJson(SensorAnalysisResult result, String variant, String total, String valid, String invalid);
}
