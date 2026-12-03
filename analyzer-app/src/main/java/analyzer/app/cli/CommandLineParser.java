package analyzer.app.cli;

import java.nio.file.Path;

public final class CommandLineParser {
    private CommandLineParser() {}

    public static CommandLineOptions parse(String[] args) {
        boolean parse = false;
        boolean show = false;
        boolean help = false;
        String analyzer = "http";
        String analysis = "basic";
        String format = "standard";
        Path json = null;
        Path report = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("--help")) {
                help = true;
                continue;
            }
            switch (arg) {
                case "--parse" -> parse = true;
                case "--show-report" -> show = true;
                case "--json", "--report", "--analyzer", "--analysis", "--report-format" -> {
                    if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                        throw new IllegalArgumentException("После " + arg + " необходимо указать значение");
                    }
                    String value = args[++i];
                    switch (arg) {
                        case "--json" -> json = Path.of(value);
                        case "--report" -> report = Path.of(value);
                        case "--analyzer" -> analyzer = value;
                        case "--analysis" -> analysis = value;
                        case "--report-format" -> format = value;
                        default -> throw new AssertionError(arg);
                    }
                }
                default -> throw new IllegalArgumentException("Неизвестный параметр: " + arg);
            }
        }

        if (!help) {
            if (parse == show) {
                throw new IllegalArgumentException("Выберите ровно один режим: --parse или --show-report");
            }
            if (report == null) {
                throw new IllegalArgumentException("Не указан --report <file.ser>");
            }
            if (!report.toString().endsWith(".ser")) {
                throw new IllegalArgumentException("Путь --report должен оканчиваться на .ser");
            }
            if (parse && json == null) {
                throw new IllegalArgumentException("Для --parse требуется --json <file.json>");
            }
            if (json != null && !json.toString().endsWith(".json")) {
                throw new IllegalArgumentException("Путь --json должен оканчиваться на .json");
            }
            if (show && json != null) {
                throw new IllegalArgumentException("--show-report загружает только .ser; --json здесь не используется");
            }
            if (json != null && json.toAbsolutePath().normalize().equals(report.toAbsolutePath().normalize())) {
                throw new IllegalArgumentException("JSON и SER не могут иметь один путь");
            }
        }
        return new CommandLineOptions(parse, show, help, analyzer, analysis, format, json, report);
    }

    public static String help() {
        return """
                Использование:
                  --parse --json parsed-result.json --report report.ser [--analyzer http] [--analysis basic|performance] [--report-format standard|detailed]
                  --show-report --report report.ser
                  --help
                Данные для --parse поступают из System.in (например, < examples/http-input.txt).
                --analyzer: http (до интеграции проектов других студентов).
                Два независимых переключателя Strategy: --analysis и --report-format.
                """;
    }
}
