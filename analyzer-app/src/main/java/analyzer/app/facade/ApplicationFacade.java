package analyzer.app.facade;

import analyzer.app.cli.CommandLineOptions;
import analyzer.core.analysis.Analyzer;
import analyzer.core.pipeline.AnalysisPipeline;
import analyzer.core.pipeline.PipelineResult;
import analyzer.core.report.ReportBuilder;
import analyzer.core.storage.JavaReportStorage;
import analyzer.core.storage.SavedReport;
import analyzer.http.analysis.BasicHttpAnalyzer;
import analyzer.http.analysis.HttpAnalysisResult;
import analyzer.http.analysis.PerformanceHttpAnalyzer;
import analyzer.http.model.HTTPRecord;
import analyzer.http.parser.HTTPParser;
import analyzer.http.report.DetailedHttpReportBuilder;
import analyzer.http.report.StandardHttpReportBuilder;
import analyzer.http.storage.JsonResultWriter;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;

public final class ApplicationFacade {
    private final CommandLineOptions options;

    public ApplicationFacade(CommandLineOptions options) {
        this.options = options;
    }

    public void run(InputStream input, PrintStream output) throws IOException, ClassNotFoundException {
        if (options.showReportMode()) {
            SavedReport<?> restored = new JavaReportStorage<SavedReport<?>>().load(options.reportPath());
            output.println("--- Загруженный сериализованный отчёт ---");
            output.print(restored.renderedText());
            return;
        }

        if (!options.analyzer().equals("http")) {
            throw new IllegalArgumentException("Пока доступен только --analyzer http; неизвестный: " + options.analyzer());
        }

        Analyzer<HTTPRecord, HttpAnalysisResult> analyzer = switch (options.analysis()) {
            case "basic" -> new BasicHttpAnalyzer();
            case "performance" -> new PerformanceHttpAnalyzer();
            default -> throw new IllegalArgumentException("Неизвестный --analysis: " + options.analysis());
        };
        ReportBuilder<HttpAnalysisResult> reportBuilder = switch (options.reportFormat()) {
            case "standard" -> new StandardHttpReportBuilder();
            case "detailed" -> new DetailedHttpReportBuilder();
            default -> throw new IllegalArgumentException("Неизвестный --report-format: " + options.reportFormat());
        };

        AnalysisPipeline<HTTPRecord, HttpAnalysisResult> pipeline = new AnalysisPipeline<>(
                new HTTPParser(), analyzer, reportBuilder,
                new JsonResultWriter(), new JavaReportStorage<>());
        PipelineResult<HTTPRecord, HttpAnalysisResult> processed =
                pipeline.run(input, options.jsonPath(), options.reportPath());
        output.print(processed.reportText());
    }
}
