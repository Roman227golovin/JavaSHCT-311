package analyzer.core.pipeline;

import analyzer.core.model.ParsedResult;

public record PipelineResult<T, R>(ParsedResult<T> parsedResult, R analysisResult, String reportText) {}