package analyzer.http.analysis;

public final class AverageMSCounter {
    private long allTime;
    private int count;

    public void addTime(int ms) {
        allTime += ms;
        count++;
    }

    public double averageMs() { return count == 0 ? 0.0 : (double) allTime / count; }
}
