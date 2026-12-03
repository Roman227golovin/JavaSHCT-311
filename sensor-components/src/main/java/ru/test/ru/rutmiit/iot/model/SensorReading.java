package ru.test.ru.rutmiit.iot.model;

import java.io.Serializable;

/** Одно показание. После создания поля изменить нельзя. */
public final class SensorReading implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String sensorId;
    private final SensorType type;
    private final double value;
    private final String unit;
    private final SensorStatus status;

    public SensorReading(String sensorId, SensorType type, double value, String unit, SensorStatus status) {
        this.sensorId = sensorId;
        this.type = type;
        this.value = value;
        this.unit = unit;
        this.status = status;
    }

    public String getSensorId() { return sensorId; }
    public SensorType getType() { return type; }
    public double getValue() { return value; }
    public String getUnit() { return unit; }
    public SensorStatus getStatus() { return status; }
}
