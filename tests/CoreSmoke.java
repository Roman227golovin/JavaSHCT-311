import analyzer.core.pipeline.AnalysisPipeline;
import analyzer.core.model.ParsedResult;
import analyzer.core.storage.JavaReportStorage;
import analyzer.core.storage.SavedReport;
import ru.test.ru.rutmiit.iot.analysis.*;
import ru.test.ru.rutmiit.iot.model.*;
import ru.test.ru.rutmiit.iot.parser.SensorParser;
import ru.test.ru.rutmiit.iot.report.*;
import java.nio.file.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class CoreSmoke {
    static void check(boolean b, String msg) { if (!b) throw new AssertionError(msg); }
    public static void main(String[] args) throws Exception {
        var pipeline = new AnalysisPipeline<SensorReading, SensorAnalysisResult>(new SensorParser(), new ExtendedSensorAnalyzer(), new DetailedSensorReportBuilder(),
          (parsed,path)-> {throw new AssertionError("JSON should not be invoked");}, new JavaReportStorage<>());
        Path ser = Path.of(args[0]);
        var input = new ByteArrayInputStream(("\uFEFFsensor-1001 TEMPERATURE 22.5 C OK\n" +
            "sensor-1002 TEMPERATURE 58.1 C WARNING\n\n" +
            "sensor-1003 HUMIDITY NaN percent OK\n").getBytes(StandardCharsets.UTF_8));
        var processed = pipeline.run(input, null, ser);
        var r = processed.analysisResult();
        check(r.getTotalLines()==4 && r.getValidLines()==2 && r.getInvalidLines()==2, "count");
        check(r.getAverages().get(SensorType.TEMPERATURE)==40.3,"average");
        check(r.getRanges().get(SensorType.TEMPERATURE).toPlainString().equals("35.6"),"range");
        check(r.getMedians().get(SensorType.TEMPERATURE).toPlainString().equals("40.3"),"median");
        check(r.getInvalidRecords().get(0).lineNumber()==3,"line number");
        var restored=new JavaReportStorage<SavedReport<SensorAnalysisResult>>().load(ser);
        check(restored.renderedText().equals(processed.reportText()),"restored text");
        check(restored.analysisResult().getRanges().equals(r.getRanges()),"restored statistics");
        var view = new SensorReportBuilder().buildFromJson(r,"IoT-датчики","110","120","50");
        check(view.contains("Всего строк: 110") && view.contains("Корректных записей: 120") && view.contains("Некорректных строк: 50"),"literal metadata");
        System.out.println("CoreSmoke PASS");
    }
}
