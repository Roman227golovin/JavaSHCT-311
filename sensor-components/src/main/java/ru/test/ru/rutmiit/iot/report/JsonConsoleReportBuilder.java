package ru.test.ru.rutmiit.iot.report;

import analyzer.core.analysis.Analyzer;
import analyzer.core.model.ParsedResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.test.ru.rutmiit.iot.analysis.SensorAnalysisResult;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.storage.JsonResultReader;
import java.io.IOException;
import java.nio.file.Path;

/** Просмотр JSON: сохранённые счётчики показываются без изменений, агрегаты считаются из records. */
public final class JsonConsoleReportBuilder {
    private final ObjectMapper mapper = new ObjectMapper();
    private final JsonResultReader reader = new JsonResultReader();

    public String build(Path path, Analyzer<SensorReading, SensorAnalysisResult> analyzer,
                        SensorJsonReportBuilder reportBuilder) throws IOException {
        JsonNode root = mapper.readTree(path.toFile());
        ParsedResult<SensorReading> parsed = reader.read(root);
        SensorAnalysisResult report = analyzer.analyze(parsed.records(), parsed.invalidLines());
        String variant = originalText(root, "variant");
        String total = originalText(root, "totalLines");
        String valid = originalText(root, "validLines");
        String invalid = originalText(root, "invalidLines");
        return reportBuilder.buildFromJson(report, variant, total, valid, invalid);
    }

    private static String originalText(JsonNode root, String field) {
        JsonNode value = root.path(field);
        return value.isMissingNode() || value.isNull() ? "не указано" : value.asText();
    }
}
