package analyzer.http.report;

import analyzer.core.model.InvalidLine;
import analyzer.core.report.ReportBuilder;
import analyzer.core.strategy.StrategyComponent;
import analyzer.http.analysis.HttpAnalysisResult;
import analyzer.http.model.HTTPRecord;
import analyzer.http.model.HTTPResponse;

import java.util.Locale;
import java.util.Map;

@StrategyComponent("report:standard")
public class StandardHttpReportBuilder implements ReportBuilder<HttpAnalysisResult> {
    protected String title() { return "ОТЧЁТ ПО HTTP-ЛОГАМ"; }
    protected void appendExtra(StringBuilder out, HttpAnalysisResult result) { /* standard format */ }

    @Override
    public String build(HttpAnalysisResult result) {
        StringBuilder out = new StringBuilder();
        out.append("============================================================\n")
                .append(title()).append("\n")
                .append("============================================================\n")
                .append("Вариант: HTTP-логи сервера\n")
                .append("Источник данных: стандартный поток ввода\n")
                .append("Алгоритм анализа: ").append(result.analysisMode()).append("\n\n")
                .append("1. Общая информация\n")
                .append("Всего строк обработано: ").append(result.totalLines()).append('\n')
                .append("Корректных записей: ").append(result.validLines()).append('\n')
                .append("Некорректных записей: ").append(result.invalidLines()).append("\n\n")
                .append("2. Статистика по HTTP-методам\n");

        for (HTTPResponse method : HTTPResponse.values()) {
            out.append(method).append(": ")
                    .append(result.methodCounts().getOrDefault(method, 0)).append('\n');
        }
        out.append("Самый частый метод: ").append(result.popularMethod()).append("\n\n")
                .append("3. Статистика по HTTP-статусам\n");
        if (result.statusCounts().isEmpty()) out.append("Нет данных\n");
        else for (Map.Entry<String, Integer> entry : result.statusCounts().entrySet()) {
            out.append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
        }

        out.append("\n4. Успешные и ошибочные запросы\n")
                .append("Успешных запросов: ").append(result.goodRequests()).append('\n')
                .append("Ошибочных запросов: ").append(result.badRequests()).append('\n')
                .append("Процент успешных: ").append(result.goodPercent()).append("%\n")
                .append("Процент ошибочных: ").append(result.badPercent()).append("%\n\n")
                .append("5. Endpoint-ы\n");
        if (result.endpointCounts().isEmpty()) out.append("Нет данных\n");
        else for (Map.Entry<String, Integer> entry : result.endpointCounts().entrySet()) {
            out.append(entry.getKey()).append("     ").append(entry.getValue()).append('\n');
        }
        out.append("Самый популярный endpoint: ").append(result.popularEndpoint()).append("\n\n")
                .append("6. Производительность\n")
                .append("Среднее время ответа: ")
                .append(String.format(Locale.ROOT, "%.2f", result.averageMs())).append(" мс\n")
                .append("Минимальное время: ").append(result.minMs()).append(" мс\n")
                .append("Максимальное время: ").append(result.maxMs()).append(" мс\n")
                .append("Самый быстрый запрос: ").append(formatRecord(result.fastest())).append('\n')
                .append("Самый медленный запрос: ").append(formatRecord(result.slowest())).append("\n\n");

        appendExtra(out, result);

        out.append("7. Некорректные строки\n");
        if (result.invalidRecords().isEmpty()) {
            out.append("Некорректных строк нет.\n");
        } else {
            for (InvalidLine line : result.invalidRecords()) {
                out.append("Строка ").append(line.lineNumber()).append(": ")
                        .append(line.line()).append('\n')
                        .append("Причина: ").append(line.reason()).append('\n');
            }
        }
        return out.toString();
    }

    private static String formatRecord(HTTPRecord record) {
        return record == null ? "Нет данных" : record.toString();
    }
}
