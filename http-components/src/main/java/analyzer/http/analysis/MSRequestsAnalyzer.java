package analyzer.http.analysis;

import analyzer.http.model.HTTPRecord;

public final class MSRequestsAnalyzer implements AnalyseInterface {
    private HTTPRecord fastest;
    private HTTPRecord slowest;

    @Override
    public void analyse(HTTPRecord rec) {
        if (fastest == null || rec.getMs() < fastest.getMs()) fastest = rec;
        if (slowest == null || rec.getMs() > slowest.getMs()) slowest = rec;
    }

    public HTTPRecord getFastest() { return fastest; }
    public HTTPRecord getSlowest() { return slowest; }
    public int getMinMs() { return fastest == null ? 0 : fastest.getMs(); }
    public int getMaxMs() { return slowest == null ? 0 : slowest.getMs(); }
}
