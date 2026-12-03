package analyzer.http.parser;

import analyzer.core.parser.ParseException;
import analyzer.core.parser.RecordParser;
import analyzer.http.model.HTTPRecord;
import analyzer.http.model.HTTPResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class HTTPParser implements RecordParser<HTTPRecord> {
    @Override
    public HTTPRecord parse(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 5) {
            throw new ParseException("Ожидалось 5 полей: время метод endpoint статус миллисекунды");
        }

        LocalDateTime time;
        try {
            time = LocalDateTime.parse(parts[0]);
        } catch (DateTimeParseException e) {
            throw new ParseException("Неверный формат даты и времени", e);
        }

        HTTPResponse method;
        try {
            method = HTTPResponse.valueOf(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new ParseException("Неизвестный HTTP-метод: " + parts[1], e);
        }

        String endpoint = parts[2];
        if (!endpoint.startsWith("/") || endpoint.contains("//")
                || (endpoint.length() > 1 && endpoint.endsWith("/"))) {
            throw new ParseException("Некорректный endpoint: " + endpoint);
        }

        if (!parts[3].matches("[1-5][0-9][0-9]")) {
            throw new ParseException("Некорректный HTTP-статус: " + parts[3]);
        }

        int ms;
        try {
            ms = Integer.parseInt(parts[4]);
        } catch (NumberFormatException e) {
            throw new ParseException("Время ответа не является целым числом", e);
        }
        if (ms < 0) throw new ParseException("Время ответа не может быть отрицательным");
        return new HTTPRecord(time, method, endpoint, parts[3], ms);
    }
}
