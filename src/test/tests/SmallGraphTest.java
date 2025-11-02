package tests;

import model.Graph;
import metrics.Metrics;
import graph.scc.TarjanSCC;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SmallGraphTest {
    @Test
    public void testSimpleSCC() throws Exception {
        File f = new File("data/dataset_small_1.json");
        Graph g = Graph.fromJson(f);
        Metrics m = new Metrics();
        TarjanSCC tar = new TarjanSCC(g, m);
        List<List<Integer>> comps = tar.run();
        assertNotNull(comps);
        assertTrue(comps.size() >= 1);
    }
}
