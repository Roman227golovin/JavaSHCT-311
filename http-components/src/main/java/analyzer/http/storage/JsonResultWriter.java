package analyzer.http.storage;

import analyzer.core.model.InvalidLine;
import analyzer.core.model.ParsedResult;
import analyzer.core.storage.ResultWriter;
import analyzer.http.model.HTTPRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonResultWriter implements ResultWriter<HTTPRecord> {
    @Override
    public void write(ParsedResult<HTTPRecord> parsed, Path path) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\n")
                .append("  \"variant\": \"HTTP-логи сервера\",\n")
                .append("  \"totalLines\": ").append(parsed.totalLines()).append(",\n")
                .append("  \"validLines\": ").append(parsed.validLines()).append(",\n")
                .append("  \"invalidLines\": ").append(parsed.invalidCount()).append(",\n")
                .append("  \"records\": [\n");

        for (int i = 0; i < parsed.records().size(); i++) {
            HTTPRecord rec = parsed.records().get(i);
            json.append("    {\"dateTime\": ").append(quoted(rec.time().toString()))
                    .append(", \"method\": ").append(quoted(rec.response().name()))
                    .append(", \"endpoint\": ").append(quoted(rec.endpoint()))
                    .append(", \"status\": ").append(Integer.parseInt(rec.status()))
                    .append(", \"responseTime\": ").append(rec.ms()).append('}');
            json.append(i + 1 == parsed.records().size() ? "\n" : ",\n");
        }

        json.append("  ],\n  \"invalidRecords\": [\n");
        for (int i = 0; i < parsed.invalidLines().size(); i++) {
            InvalidLine invalid = parsed.invalidLines().get(i);
            json.append("    {\"lineNumber\": ").append(invalid.lineNumber())
                    .append(", \"line\": ").append(quoted(invalid.line()))
                    .append(", \"reason\": ").append(quoted(invalid.reason())).append('}');
            json.append(i + 1 == parsed.invalidLines().size() ? "\n" : ",\n");
        }
        json.append("  ]\n}\n");
        Files.writeString(path, json.toString(), StandardCharsets.UTF_8);
    }

    private static String quoted(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (ch < 0x20) out.append(String.format("\\u%04x", (int) ch));
                    else out.append(ch);
                }
            }
        }
        return out.append('"').toString();
    }
}
