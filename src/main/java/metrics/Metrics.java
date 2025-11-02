package metrics;


public class Metrics {
    public long dfsVisits = 0;
    public long dfsEdges = 0;
    public long kahnPushes = 0;
    public long kahnPops = 0;
    public long relaxations = 0;
    private long startNano = 0;
    public void start(){ startNano = System.nanoTime(); }
    public long elapsedMillis(){ return (System.nanoTime() - startNano)/1_000_000; }
    public String summary(){
        return String.format("dfsVisits=%d, dfsEdges=%d, kahnPushes=%d, kahnPops=%d, relaxations=%d, timeMs=%d",
                dfsVisits, dfsEdges, kahnPushes, kahnPops, relaxations, elapsedMillis());
    }
}
