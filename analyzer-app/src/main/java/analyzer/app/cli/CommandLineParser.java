package analyzer.app.cli;

import java.nio.file.Path;

public final class CommandLineParser {
    private CommandLineParser() {}

    public static CommandLineOptions parse(String[] args) {
        boolean parse = false;
        boolean show = false;
        boolean help = false;
        String analyzer = null;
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
            if (parse && ((report == null) != (json == null))) {
                throw new IllegalArgumentException("Для сохранения укажите одновременно --json <file.json> и --report <file.ser>");
            }
            if (show && (report == null) == (json == null)) {
                throw new IllegalArgumentException("Для --show-report укажите ровно один файл: --report или --json");
            }
            if (report != null && !report.toString().endsWith(".ser")) {
                throw new IllegalArgumentException("Путь --report должен оканчиваться на .ser");
            }
            if (json != null && !json.toString().endsWith(".json")) {
                throw new IllegalArgumentException("Путь --json должен оканчиваться на .json");
            }
            if (json != null && report != null && json.toAbsolutePath().normalize().equals(report.toAbsolutePath().normalize())) {
                throw new IllegalArgumentException("JSON и SER не могут иметь один путь");
            }
        }
        // Без явного --analyzer сохраняем прежний HTTP по умолчанию для --parse,
        // а --show-report --json сохраняет совместимость с индивидуальной ПЗ3 IoT.
        if (analyzer == null) analyzer = show && json != null ? "sensors" : "http";
        return new CommandLineOptions(parse, show, help, analyzer, analysis, format, json, report);
    }

    public static String help() {
        return """
                Использование:
                  --parse [--json result.json --report report.ser] [--analyzer http|sensors] [--analysis basic|performance|extended] [--report-format standard|detailed]
                  --show-report --report report.ser
                  --show-report --json result.json [--analyzer sensors] [--analysis basic|extended] [--report-format standard|detailed]
                  --help
                Данные для --parse поступают из System.in. Без путей отчёт выводится только в консоль.
                HTTP: basic|performance; IoT: basic|extended. Формат: standard|detailed.
                При просмотре SER выводится сохранённый текст без повторного анализа.
                Просмотр JSON (IoT): счётчики из файла без изменений; агрегаты из массива records.
                """;
    }
}
