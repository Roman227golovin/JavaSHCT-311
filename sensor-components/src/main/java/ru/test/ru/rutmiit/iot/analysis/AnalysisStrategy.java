package ru.test.ru.rutmiit.iot.analysis;

import java.util.List;
import ru.test.ru.rutmiit.iot.model.SensorReading;

/** Общий интерфейс для отдельных расчётов (паттерн Strategy). */
public interface AnalysisStrategy {
    void analyze(List<SensorReading> readings, SensorAnalysisResult.Builder result);
}
