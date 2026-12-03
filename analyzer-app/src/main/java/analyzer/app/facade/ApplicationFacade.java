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

import ru.test.ru.rutmiit.iot.analysis.SensorAnalysisResult;
import ru.test.ru.rutmiit.iot.analysis.SensorAnalyzer;
import ru.test.ru.rutmiit.iot.analysis.ExtendedSensorAnalyzer;
import ru.test.ru.rutmiit.iot.model.SensorReading;
import ru.test.ru.rutmiit.iot.parser.SensorParser;
import ru.test.ru.rutmiit.iot.report.SensorReportBuilder;
import ru.test.ru.rutmiit.iot.report.DetailedSensorReportBuilder;
import ru.test.ru.rutmiit.iot.report.JsonConsoleReportBuilder;
import ru.test.ru.rutmiit.iot.report.SensorJsonReportBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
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
            if (options.jsonPath() != null) {
                if (!options.analyzer().equals("sensors")) {
                    throw new IllegalArgumentException("Просмотр JSON поддерживается для --analyzer sensors");
                }
                output.print(new JsonConsoleReportBuilder().build(options.jsonPath(), sensorAnalyzer(), sensorReportBuilder()));
                return;
            }
            SavedReport<?> restored = new JavaReportStorage<SavedReport<?>>().load(options.reportPath());
            output.println("--- Загруженный сериализованный отчёт ---");
            output.print(restored.renderedText());
            return;
        }

        checkOutputPaths();
        switch (options.analyzer()) {
            case "http" -> runHttp(input, output);
            case "sensors" -> runSensors(input, output);
            default -> throw new IllegalArgumentException("Неизвестный --analyzer: " + options.analyzer());
        }
    }

    private void runHttp(InputStream input, PrintStream output) throws IOException {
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

    private Analyzer<SensorReading, SensorAnalysisResult> sensorAnalyzer() {
        return switch (options.analysis()) {
            case "basic" -> new SensorAnalyzer();
            case "extended" -> new ExtendedSensorAnalyzer();
            default -> throw new IllegalArgumentException("Неизвестный --analysis для sensors: " + options.analysis());
        };
    }

    private SensorJsonReportBuilder sensorReportBuilder() {
        return switch (options.reportFormat()) {
            case "standard" -> new SensorReportBuilder();
            case "detailed" -> new DetailedSensorReportBuilder();
            default -> throw new IllegalArgumentException("Неизвестный --report-format: " + options.reportFormat());
        };
    }

    private void runSensors(InputStream input, PrintStream output) throws IOException {
        AnalysisPipeline<SensorReading, SensorAnalysisResult> pipeline = new AnalysisPipeline<>(
                new SensorParser(), sensorAnalyzer(), sensorReportBuilder(),
                new ru.test.ru.rutmiit.iot.storage.JsonResultWriter(), new JavaReportStorage<>());
        output.print(pipeline.run(input, options.jsonPath(), options.reportPath()).reportText());
    }

    private void checkOutputPaths() throws IOException {
        Path json = options.jsonPath();
        Path report = options.reportPath();
        if (json == null && report == null) return; // анализ только в консоль
        if (Files.isDirectory(json) || Files.isDirectory(report)) {
            throw new IllegalArgumentException("Укажите пути к файлам, а не каталогам");
        }
        if (Files.exists(json) && Files.exists(report) && Files.isSameFile(json, report)) {
            throw new IllegalArgumentException("JSON и SER ссылаются на один файл");
        }
        Files.createDirectories(json.toAbsolutePath().getParent());
        Files.createDirectories(report.toAbsolutePath().getParent());
    }
}
