# ПЗ №4 — групповая интеграция Java

Объединены HTTP-логи сервера (проект товарища JavaSHCT-311) и вариант 15 «IoT-датчики» (последняя исправленная версия ПЗ3). Исходники `http-components` сохранены без изменений. Индивидуальные проекты не нужно удалять: этот каталог — отдельный групповой проект.

## Сборка

Требуется JDK 25 (как в исходном проекте товарища) и Maven. Jackson 2.17.2 подключён через pom.xml модуля `sensor-components`.

Откройте корневой `pom.xml` в IntelliJ IDEA как Maven-проект, установите Project SDK 25 и выполните Reload All Maven Projects. Из корня проекта:

```bash
mvn clean package
```

Собираются все четыре модуля. Итоговый исполняемый JAR: `analyzer-app/target/analyzer-app-1.0-SNAPSHOT.jar`. Если доступен только JDK 21, исходники совместимы с ним: `mvn -Dmaven.compiler.release=21 clean package` (в среде подготовки проверялся javac 21, а не Maven).

## Запуск в IntelliJ IDEA

Run → Edit Configurations → Application:

- Main class: `analyzer.app.Main`.
- Use classpath of module: `analyzer-app`.
- Working directory: корень группового проекта (`group-analyzer`).
- Redirect input from: путь к файлу из `examples`. Для анализа этот пункт нужен; для восстановления отчёта выключите его.
- Program arguments: одна строка из примеров ниже. Имена выходных файлов выбирайте разными, чтобы результаты участников не перезаписывались.

### 1. IoT: базовый анализ и стандартный отчёт

Вход: `examples/iot-input.txt`.

```text
--analyzer sensors --analysis basic --report-format standard --parse --json iot-result.json --report iot-report.ser
```

Ожидается 6 корректных показаний, по 2 каждого типа. Средние 40.3 / 67.5 / 896.0; OK 3, WARNING 2, ERROR 1.

### 2. IoT: расширенный анализ и подробный отчёт

Тот же вход.

```text
--analyzer sensors --analysis extended --report-format detailed --parse --json iot-extended.json --report iot-extended.ser
```

Дополнительно медианы и размах (температура: 40.3 и 35.6), проценты типов и статусов в подробном отчёте. Флаги независимы: можно использовать `extended + standard` или `basic + detailed`. Подробный формат выводит доли, а расширенный анализ рассчитывает медиану и размах.

### 3. HTTP: вариант товарища

Вход: `examples/http-input.txt`.

```text
--analyzer http --analysis basic --report-format standard --parse --json http-result.json --report http-report.ser
```

```text
--analyzer http --analysis performance --report-format detailed --parse --json http-performance.json --report http-performance.ser
```

### 4. Восстановление отчёта

Отключить Redirect input. Готовый сохранённый текст (для любого варианта):

```text
--show-report --report iot-report.ser
```

```text
--show-report --report http-report.ser
```

Дополнительный режим ПЗ3 IoT, человекочитаемый просмотр JSON:

```text
--show-report --json iot-result.json
```

Счётчики `totalLines`, `validLines`, `invalidLines` и `variant` отображаются как записаны в JSON. Агрегаты (средние, min/max, количество по типам и статусам) рассчитываются по `records`, так как в старом JSON их нет. Сам файл не перезаписывается. Если счётчик ошибок ненулевой, но список пуст, выводится пояснение об отсутствии деталей. Поддерживаются `--analysis basic|extended` и `--report-format standard|detailed` и при просмотре JSON. Для HTTP прежний способ восстановления через SER сохранён; просмотр HTTP JSON не добавлялся.

Важно: групповой SER содержит `SavedReport` (результат анализа + готовый текст), а не только индивидуальный `SensorAnalysisResult` из ПЗ3. Старые индивидуальные SER нужно заново создать в новом проекте; JSON прежнего формата IoT можно просматривать.

### 5. Консольный режим без файлов и справка

```text
--analyzer sensors --analysis basic --report-format standard --parse
```

```text
--help
```

Для `--parse` можно не указывать пути вообще (только консоль). Если требуется сохранение, указываются оба пути. Если `--analyzer` отсутствует, при анализе используется HTTP по умолчанию, при просмотре JSON — IoT.

## Архитектура

```
group-analyzer (parent pom)
├── analyzer-core      — общие интерфейсы, модели, единый цикл, SER
├── http-components    — исходные HTTP-компоненты товарища
├── sensor-components  — IoT-компоненты из ПЗ2/3 + новые стратегии
└── analyzer-app       — Main, CLI, ApplicationFacade (сборка зависимостей)
```

Зависимости Maven:

```
analyzer-app ──→ http-components ──→ analyzer-core
             ├─→ sensor-components → analyzer-core
             └─────────────────────→ analyzer-core
```

В `analyzer-core` нет зависимостей от конкретных модулей. `AnalysisPipeline<T, R>` получает `RecordParser<T>`, `Analyzer<T,R>`, `ReportBuilder<R>`, `ResultWriter<T>` и `ReportStorage<SavedReport<R>>` через конструктор. Core один раз читает строки, сохраняет ошибки, вызывает анализ, строит отчёт и при указанных путях сохраняет JSON и SER. В pipeline не создаются конкретные стратегии и нет `switch`/`instanceof` по варианту. Выбор производится в `ApplicationFacade` по CLI-флагам. В core добавлена только обработка BOM в первой строке (из индивидуальной ПЗ3). Общий цикл не дублирован.

## Что показать на защите

1. Корневой `pom.xml`, зависимости модулей и интерфейсы core.
2. Конструктор `AnalysisPipeline` и его единый цикл обработки.
3. `ApplicationFacade`: выбор анализатора и построителя отчётов независимо друг от друга.
4. IoT: `SensorParser implements RecordParser<SensorReading>`; `SensorAnalyzer` и `ExtendedSensorAnalyzer` реализуют общий `Analyzer`; `SensorReportBuilder` и `DetailedSensorReportBuilder` реализуют общий контракт `ReportBuilder` через `SensorJsonReportBuilder`.
5. Внутренние стратегии ПЗ2 сохранены (`CountByTypeStrategy`, `CountByStatusStrategy`, `ValueStatisticsStrategy`); расширенный вариант добавляет `ExtendedValueStatisticsStrategy`.
6. Запустить две комбинации с одинаковым входом и затем оба варианта данных. Восстановить SER без повторного анализа.

## Проверка

- Все 52 Java-файла основных модулей скомпилированы javac 21 с изолированными заглушками API Jackson. Заглушки не входят в проект и не используются при Maven-сборке.
- В реальных Java-запусках проверены все восемь комбинаций variant / analysis / format, корректные и некорректные данные, пустой ввод, CLI-ошибки, HTTP JSON и SER, а также сохранение и загрузка IoT SER напрямую через pipeline. Проверено форматирование сохранённых JSON-счётчиков через `buildFromJson`.
- Maven и настоящая библиотека Jackson недоступны в среде подготовки; фактическое чтение/запись IoT JSON и сборку Maven нужно проверить локально. Не утверждается, что эти проверки уже пройдены.
- После сборки выполните `python tests/smoke_test.py` (Python 3). Скрипт проверяет 8 комбинаций на настоящем JAR, файлы JSON и SER, восстановление, сохранение вручную изменённых счётчиков 110/120/50, неизменность файла, некорректный и пустой ввод. Выходные файлы теста создаются во временной папке. `tests/CoreSmoke.java` — дополнительный исходник проведённой проверки core.
