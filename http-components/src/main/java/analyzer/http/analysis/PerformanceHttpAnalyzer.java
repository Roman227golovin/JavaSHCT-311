package analyzer.http.analysis;

import analyzer.core.strategy.StrategyComponent;
import analyzer.http.model.HTTPRecord;
import java.util.List;

@StrategyComponent("analysis:performance")
public final class PerformanceHttpAnalyzer extends AbstractHttpAnalyzer {
    @Override protected String mode() { return "performance"; }

    @Override
    protected Insights performanceInsights(List<HTTPRecord> records) {
        if (records.isEmpty()) return new Insights(null, 0);
        List<Integer> sorted = records.stream().map(HTTPRecord::getMs).sorted().toList();
        int index = (int) Math.ceil(0.95 * sorted.size()) - 1;
        int over200 = (int) records.stream().filter(r -> r.getMs() > 200).count();
        return new Insights(sorted.get(index), over200);
    }
}
