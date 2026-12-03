package ru.test.ru.rutmiit.iot.storage;

import analyzer.core.model.ParsedResult;
import analyzer.core.storage.ResultWriter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonResultWriter implements ResultWriter<SensorReading> {
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public void write(ParsedResult<SensorReading> parsed, Path path) throws IOException {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("variant", "IoT-датчики");
        json.put("totalLines", parsed.totalLines());
        json.put("validLines", parsed.validLines());
        json.put("invalidLines", parsed.invalidCount());
        json.put("records", parsed.records());
        json.put("invalidRecords", parsed.invalidLines());
        Files.createDirectories(path.toAbsolutePath().getParent());
        try (var output = Files.newOutputStream(path)) {
            mapper.writeValue(output, json);
        }
    }
}
