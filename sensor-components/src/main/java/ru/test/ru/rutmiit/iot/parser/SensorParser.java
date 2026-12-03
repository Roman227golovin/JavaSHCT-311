package ru.test.ru.rutmiit.iot.parser;

import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorType;
import ru.test.ru.rutmiit.iot.model.SensorStatus;

import analyzer.core.parser.RecordParser;

public final class SensorParser implements RecordParser<SensorReading> {
    @Override
    public SensorReading parse(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Пустая строка");
        }
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Строка должна содержать 5 полей");
        }
        String sensorId = parts[0];
        String unit = parts[3];
        SensorType type;
        try {
            type = SensorType.valueOf(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный тип датчика: " + parts[1]);
        }
        SensorStatus status;
        try {
            status = SensorStatus.valueOf(parts[4]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный статус: " + parts[4]);
        }
        double value;
        try {
            value = Double.parseDouble(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Значение должно быть числом");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Значение должно быть конечным числом");
        }
        boolean correctUnit =
                type == SensorType.TEMPERATURE && unit.equals("C")
                || type == SensorType.HUMIDITY && unit.equals("percent")
                || type == SensorType.PRESSURE && unit.equals("hPa");
        if (!correctUnit) {
            throw new IllegalArgumentException("Неверная единица измерения");
        }
        return new SensorReading(sensorId, type, value, unit, status);
    }
}
