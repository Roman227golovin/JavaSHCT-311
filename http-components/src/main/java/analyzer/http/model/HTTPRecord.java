package analyzer.http.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public record HTTPRecord(LocalDateTime time, HTTPResponse response, String endpoint,
                         String status, int ms) implements Serializable {
    private static final long serialVersionUID = 1L;

    public HTTPRecord {
        Objects.requireNonNull(time);
        Objects.requireNonNull(response);
        Objects.requireNonNull(endpoint);
        Objects.requireNonNull(status);
        if (ms < 0) throw new IllegalArgumentException("Время ответа не может быть отрицательным");
    }

    public LocalDateTime getTime() { return time; }
    public HTTPResponse getResponse() { return response; }
    public String getEndpoint() { return endpoint; }
    public String getStatus() { return status; }
    public int getMs() { return ms; }

    @Override
    public String toString() {
        return "%s %s %s %s %d".formatted(time, response, endpoint, status, ms);
    }
}
