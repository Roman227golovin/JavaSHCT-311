package ru.test.ru.rutmiit.iot.storage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import analyzer.core.model.InvalidLine;
import analyzer.core.model.ParsedResult;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.model.SensorStatus;
import ru.test.ru.rutmiit.iot.model.SensorType;

/** Читает данные парсинга из JSON. Это не восстановление сериализованного отчёта! */
public final class JsonResultReader {
    private final ObjectMapper mapper = new ObjectMapper();

    /** Чтение массивов из JSON. Сохранённые счётчики не изменяются и не проверяются. */
    public ParsedResult<SensorReading> read(Path path) throws IOException {
        return read(mapper.readTree(path.toFile()));
    }

    public ParsedResult<SensorReading> read(JsonNode root) {
        if (root == null || !root.isObject())
            throw new IllegalArgumentException("JSON должен содержать объект");

        JsonNode recordsNode = root.path("records");
        JsonNode invalidNode = root.path("invalidRecords");
        if (!recordsNode.isArray() || !invalidNode.isArray())
            throw new IllegalArgumentException("В JSON обязательны массивы records и invalidRecords");

        List<SensorReading> readings = new ArrayList<>();
        for (JsonNode node : recordsNode) {
            JsonNode valueNode = node.path("value");
            if (!valueNode.isNumber() || !Double.isFinite(valueNode.asDouble()))
                throw new IllegalArgumentException("В записи JSON поле value должно быть конечным числом");
            readings.add(new SensorReading(
                    text(node, "sensorId"),
                    SensorType.valueOf(text(node, "type")),
                    valueNode.asDouble(),
                    text(node, "unit"),
                    SensorStatus.valueOf(text(node, "status"))
            ));
        }

        List<InvalidLine> invalidLines = new ArrayList<>();
        for (JsonNode node : invalidNode) {
            JsonNode numberNode = node.path("lineNumber");
            if (!numberNode.isIntegralNumber() || !numberNode.canConvertToInt()
                    || numberNode.asInt() < 1)
                throw new IllegalArgumentException("Некорректный lineNumber в JSON");
            invalidLines.add(new InvalidLine(
                    numberNode.asInt(),
                    text(node, "line"),
                    text(node, "reason")
            ));
        }

        return new ParsedResult<>(readings, invalidLines, readings.size() + invalidLines.size());
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isTextual())
            throw new IllegalArgumentException("В JSON отсутствует строковое поле: " + field);
        return value.asText();
    }
}
