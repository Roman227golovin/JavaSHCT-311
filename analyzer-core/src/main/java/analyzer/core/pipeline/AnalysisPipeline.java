package analyzer.core.pipeline;

import analyzer.core.analysis.Analyzer;
import analyzer.core.model.InvalidLine;
import analyzer.core.model.ParsedResult;
import analyzer.core.parser.RecordParser;
import analyzer.core.report.ReportBuilder;
import analyzer.core.storage.ReportStorage;
import analyzer.core.storage.ResultWriter;
import analyzer.core.storage.SavedReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AnalysisPipeline<T, R extends Serializable> {
    private final RecordParser<T> parser;
    private final Analyzer<T, R> analyzer;
    private final ReportBuilder<R> reportBuilder;
    private final ResultWriter<T> parsedWriter;
    private final ReportStorage<SavedReport<R>> reportStorage;

    public AnalysisPipeline(
            RecordParser<T> parser,
            Analyzer<T, R> analyzer,
            ReportBuilder<R> reportBuilder,
            ResultWriter<T> parsedWriter,
            ReportStorage<SavedReport<R>> reportStorage) {
        this.parser = Objects.requireNonNull(parser);
        this.analyzer = Objects.requireNonNull(analyzer);
        this.reportBuilder = Objects.requireNonNull(reportBuilder);
        this.parsedWriter = Objects.requireNonNull(parsedWriter);
        this.reportStorage = Objects.requireNonNull(reportStorage);
    }

    public PipelineResult<T, R> run(InputStream input, Path jsonPath, Path reportPath) throws IOException {
        Objects.requireNonNull(input);
        List<T> records = new ArrayList<>();
        List<InvalidLine> invalidLines = new ArrayList<>();
        int lineNumber = 0;

        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            try {
                String data = lineNumber == 1 && line.startsWith("\uFEFF") ? line.substring(1) : line;
                T record = parser.parse(data);
                if (record == null) {
                    throw new IllegalArgumentException("Парсер вернул null");
                }
                records.add(record);
            } catch (IllegalArgumentException ex) {
                invalidLines.add(new InvalidLine(lineNumber, line, ex.getMessage()));
            }
        }

        ParsedResult<T> parsed = new ParsedResult<>(records, invalidLines, lineNumber);
        R result = analyzer.analyze(parsed.records(), parsed.invalidLines());
        String reportText = reportBuilder.build(result);

        if (jsonPath != null) {
            parsedWriter.write(parsed, jsonPath);
        }
        if (reportPath != null) {
            reportStorage.save(new SavedReport<>(result, reportText), reportPath);
        }
        return new PipelineResult<>(parsed, result, reportText);
    }
}
