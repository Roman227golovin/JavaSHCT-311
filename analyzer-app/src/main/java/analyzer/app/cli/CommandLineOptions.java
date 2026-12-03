package analyzer.app.cli;

import java.nio.file.Path;

public record CommandLineOptions(boolean parseMode, boolean showReportMode, boolean help,
                                 String analyzer, String analysis, String reportFormat,
                                 Path jsonPath, Path reportPath) {}
