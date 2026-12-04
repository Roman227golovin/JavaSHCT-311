package analyzer.http.report;

import analyzer.core.strategy.StrategyComponent;
import analyzer.http.analysis.HttpAnalysisResult;

@StrategyComponent("report:detailed")
public final class DetailedHttpReportBuilder extends StandardHttpReportBuilder {
    @Override protected String title() { return "ПОДРОБНЫЙ ОТЧЁТ ПО HTTP-ЛОГАМ"; }

    @Override
    protected void appendExtra(StringBuilder out, HttpAnalysisResult result) {
        out.append("Дополнительно: показатели производительности\n");
        if (result.percentile95Ms() == null) {
            out.append("P95: недоступен для алгоритма basic\n");
        } else {
            out.append("P95 времени ответа: ").append(result.percentile95Ms()).append(" мс\n");
        }
        if (result.over200MsCount() != null) {
            out.append("Запросов дольше 200 мс: ").append(result.over200MsCount()).append('\n');
        }
        out.append("\n");
    }
}
