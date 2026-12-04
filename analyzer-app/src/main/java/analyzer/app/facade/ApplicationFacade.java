package analyzer.app.facade;

import analyzer.app.cli.CommandLineOptions;
import analyzer.core.analysis.Analyzer;
import analyzer.core.pipeline.AnalysisPipeline;
import analyzer.core.pipeline.PipelineResult;
import analyzer.core.report.ReportBuilder;
import analyzer.core.storage.JavaReportStorage;
import analyzer.core.storage.SavedReport;
import analyzer.core.strategy.StrategyComponent;
import analyzer.core.strategy.StrategyRegistry;
import analyzer.core.strategy.StrategyScanner;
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

        StrategyRegistry registry = new StrategyRegistry();
        StrategyScanner scanner = new StrategyScanner();
        scanner.scan("analyser.http", registry);

        @SuppressWarnings("unchecked")
        Analyzer<HTTPRecord, HttpAnalysisResult> analyzer =
                (Analyzer<HTTPRecord, HttpAnalysisResult>)registry.create(
                        "analysis:" + options.analysis(), Analyzer.class
        );

        @SuppressWarnings("unchecked")
        ReportBuilder<HttpAnalysisResult> reportBuilder =
                (ReportBuilder<HttpAnalysisResult>)registry.create(
                        "report:" + options.reportFormat(), ReportBuilder.class
        );

        AnalysisPipeline<HTTPRecord, HttpAnalysisResult> pipeline = new AnalysisPipeline<>(
                new HTTPParser(), analyzer, reportBuilder,
                new JsonResultWriter(), new JavaReportStorage<>());
        PipelineResult<HTTPRecord, HttpAnalysisResult> processed =
                pipeline.run(input, options.jsonPath(), options.reportPath());
        output.print(processed.reportText());
    }
}
