package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;
import java.util.List;

public final class BasicHttpAnalyzer extends AbstractHttpAnalyzer {
    @Override protected String mode() { return "basic"; }
    @Override protected Insights performanceInsights(List<HTTPRecord> records) {
        return new Insights(null, null);
    }
}
