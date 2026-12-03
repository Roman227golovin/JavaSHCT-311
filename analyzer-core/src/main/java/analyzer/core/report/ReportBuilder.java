package analyzer.core.report;

@FunctionalInterface
public interface ReportBuilder<R> {
    String build(R report);
}
