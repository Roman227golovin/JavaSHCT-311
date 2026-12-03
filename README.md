# Групповой анализатор — практическое задание 4 (HTTP-модуль)

Это переработанная версия исходного `analyzer.zip`, рассчитанная на **Java 21+ (включая Java 25)** и Maven. Сейчас подключён **только HTTP-вариант**. Проекты других участников добавляются как отдельные Maven-модули без изменений в общем `AnalysisPipeline`.

## Сборка

В IntelliJ IDEA: **File → Open → `group-analyzer/pom.xml` → Open as Project**, настрой JDK 21 или 25, нажми **Reload All Maven Projects**.

В терминале из корня проекта:

```bash
mvn clean package
```

Собираются `analyzer-core`, `http-components`, `analyzer-app`. Последний модуль собирает исполняемый JAR вместе с зависимыми модулями:

`analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar`

Если в IDEA установлена JDK 25, она может компилировать проект с `maven.compiler.release=21`: это минимальная версия, а не требование установить именно Java 21. Чтобы **обязательно** компилировать под API Java 25, поменяй это свойство на `25` в корневом POM и запускай Maven на JDK 25.

## Запуск

В командах ниже рабочая папка — корень `group-analyzer`.

```bash
# Базовый анализ, стандартный отчёт, оба файла
java -jar analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar \
  --parse --analyzer http --analysis basic --report-format standard \
  --json parsed.json --report report.ser < examples/http-input.txt

# Другой алгоритм анализа и другой формат отчёта
java -jar analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar \
  --parse --analyzer http --analysis performance --report-format detailed \
  --json parsed-detailed.json --report detailed.ser < examples/http-invalid-input.txt

# Десериализация ранее сохранённого объекта отчёта (не читает System.in)
java -jar analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar \
  --show-report --report detailed.ser

# Справка
java -jar analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar --help
```

Чтобы запустить из IntelliJ без JAR, выбери `analyzer.app.Main` в `analyzer-app` и укажи параметры в Run Configuration. Для подачи файла на stdin проще использовать терминал IDE (как в примерах выше). **Java-код не открывает входной файл напрямую**.

## Структура и зависимости

```text
group-analyzer/
├── pom.xml                      # parent: packaging=pom; one Maven reactor
├── analyzer-core/               # общие контракты и единый AnalysisPipeline
│   └── src/main/java/analyzer/core/
│       ├── parser/RecordParser.java
│       ├── analysis/Analyzer.java
│       ├── report/ReportBuilder.java
│       ├── storage/ResultWriter.java, ReportStorage.java, SavedReport.java
│       ├── model/ParsedResult.java, InvalidLine.java
│       └── pipeline/AnalysisPipeline.java
├── http-components/             # реализация HTTP-варианта; depends on core
│   └── src/main/java/analyzer/http/
│       ├── model/HTTPRecord.java, HTTPResponse.java
│       ├── parser/HTTPParser.java
│       ├── analysis/BasicHttpAnalyzer.java, PerformanceHttpAnalyzer.java,
│       │          AbstractHttpAnalyzer.java и 4 исходных накопителя статистики
│       ├── report/StandardHttpReportBuilder.java, DetailedHttpReportBuilder.java
│       └── storage/JsonResultWriter.java
├── analyzer-app/                # CLI, Facade, создание стратегий
│   └── src/main/java/analyzer/app/Main.java
└── examples/                    # входные данные для проверки
```

**Направление Maven-зависимостей:** `http-components -> analyzer-core`; `analyzer-app -> http-components, analyzer-core`. Обратных зависимостей нет.

## Где Strategy и как происходит переключение

Один `AnalysisPipeline<T, R>` принимает через конструктор:

- `RecordParser<T>` — парсер одной строки;
- `Analyzer<T,R>` — **Strategy №1**;
- `ReportBuilder<R>` — **Strategy №2**;
- `ResultWriter<T>` — запись JSON;
- `ReportStorage<SavedReport<R>>` — запись/чтение `.ser`.

Компоненты для HTTP создаются **только в** `ApplicationFacade` (`analyzer-app`). Параметр `--analysis basic|performance` выбирает `BasicHttpAnalyzer` или `PerformanceHttpAnalyzer`. Обе стратегии считают обязательную статистику, но `performance` дополнительно вычисляет P95 и количество запросов медленнее 200 мс. Параметр `--report-format standard|detailed` **независимо** выбирает `StandardHttpReportBuilder` или `DetailedHttpReportBuilder`. Последний показывает дополнительные показатели, если алгоритм их посчитал.

Все 4 комбинации допустимы. В `AnalysisPipeline` **нет** `switch`, `if` по типу варианта или `instanceof` для выбора конкретной реализации. Сам pipeline вызывается одинаково при любой комбинации:

```java
AnalysisPipeline<HTTPRecord, HttpAnalysisResult> pipeline = new AnalysisPipeline<>(
    parser, analyzer, reportBuilder, jsonWriter, serStorage);
pipeline.run(System.in, jsonPath, reportPath);
```

`ApplicationFacade` оставлен как паттерн **Facade**: он скрывает настройку и запуск; `Main` короткий.

## Изменения относительно analyzer.zip

| Исходная реализация | Новая реализация / исправление |
|---|---|
| `HTTPAnalyseFacade` содержал общий цикл и знал классы HTTP | Цикл находится в независимом `analyzer-core/AnalysisPipeline` |
| `HTTPParser` накапливал внутренние счётчики и строки | Парсер разбирает **только одну строку**, `ParsedResult` создаёт общий pipeline |
| `AnalyseInterface.getResult(): Object[]` + приведения | Специализированные типизированные геттеры четырёх накопителей, общий `Analyzer<T,R>` возвращает `HttpAnalysisResult` |
| В `.ser` попадали экземпляры анализаторов | Сохраняется `SavedReport<HttpAnalysisResult>`: уже вычисленная статистика + точный текст отчёта |
| `--show-report` печатал `ClassName@hash` | Выводится сохранённый текст, данные доступны внутри сериализованного объекта |
| JSON содержал `List<String>` | JSON содержит массив структурированных HTTP-записей и массив ошибок с номерами строк |
| Среднее время делилось на число **всех** строк | Среднее считается по числу **корректных** HTTP-запросов |
| В отчёт могла попасть некорректная HTTP-строка | Парсер проверяет число полей, время, метод, endpoint, статус, миллисекунды; ошибки не останавливают обработку |
| В одном классе не было независимых сменных алгоритмов | Добавлены `basic/performance` и `standard/detailed` |

**Совместимость файлов:** `.ser`, созданный старой версией приложения, имеет другой тип сохраняемого объекта и **не читается** новым `--show-report`. Сгенерируй его заново через `--parse`.

**Безопасность:** `ObjectInputStream` используй только для `.ser` из доверенных источников. Это не шифрование.

JSON создаётся встроенным `JsonResultWriter` без Jackson, чтобы при сборке не было дополнительных библиотек. Он экранирует JSON-строки и создаёт структуру `variant`, `totalLines`, `validLines`, `invalidLines`, `records` и `invalidRecords`.

## Как добавить проект товарища

1. Создать Maven-модуль `payment-components` рядом с `http-components` (со своим `pom.xml`).
2. Добавить `<module>payment-components</module>` в **корневой** `pom.xml`.
3. В `payment-components/pom.xml` добавить зависимость на `analyzer-core`, **не наоборот**.
4. Реализовать `RecordParser<PaymentRecord>`, `Analyzer<PaymentRecord, PaymentAnalysisResult>` и `ReportBuilder<PaymentAnalysisResult>`, а также соответствующий `ResultWriter<PaymentRecord>`.
5. В `analyzer-app/pom.xml` добавить зависимость на `payment-components`.
6. В `ApplicationFacade` добавить ветку создания `Payment...` по `--analyzer payments` и варианты стратегий для него. **Не менять** `AnalysisPipeline`.

Для ещё одной *независимой* стратегии отчёта другого студента достаточно реализовать `ReportBuilder<PaymentAnalysisResult>` и добавить вариант переключателя в app.

## Проверки

На машине с Maven достаточно `mvn clean package`, а затем команды выше. Также включён локальный smoke-тест `bash scripts/smoke-test.sh`, который использует только Java 21+ и Python 3 (Maven для него не нужен) и проверяет четыре комбинации Strategy, JSON, `.ser`, ошибки и пустой ввод.
