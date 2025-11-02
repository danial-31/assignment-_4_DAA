package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import graph.dagsp.DAGShortestPaths;
import graph.scc.TarjanSCC;
import graph.scc.topo.TopologicalSorter;
import metrics.Metrics;
import model.Graph;

import java.io.File;
import java.util.*;

/**
 * Main entry: runs SCC, condensation, topo order, DAG SP shortest & longest.
 *
 * Usage:
 *   java -jar smart-scheduling.jar path/to/data.json
 */
public class App {
    public static void main(String[] args) throws Exception {
        if(args.length==0){
            System.out.println("Usage: java -jar smart-scheduling.jar path/to/data.json");
            return;
        }
        File f = new File(args[0]);
        Graph g = Graph.fromJson(f);
        Metrics m = new Metrics();
        System.out.println("Loaded graph: n=" + g.n + " directed=" + g.directed + " weightModel=" + g.weightModel);

        // SCC
        TarjanSCC tar = new TarjanSCC(g, m);
        List<List<Integer>> comps = tar.run();
        System.out.println("SCC count: " + comps.size());
        for(int i=0;i<comps.size();i++){
            System.out.println("Comp " + i + " size=" + comps.get(i).size() + " nodes=" + comps.get(i));
        }

        // Condensation
        TarjanSCC.Condensation cond = tar.buildCondensation(comps, g);
        System.out.println("Condensation nodes: " + cond.compCount);
        for(int i=0;i<cond.compCount;i++){
            System.out.println("Edges from comp " + i + " -> " + cond.compAdj.get(i));
        }

        // Topo on condensation
        TopologicalSorter topo = new TopologicalSorter(cond.compAdj, m);
        List<Integer> compOrder = topo.kahn();
        System.out.println("Topological order of components: " + compOrder);

        // Derived order of original tasks: flatten components by compOrder (within each comp nodes as given)
        List<Integer> tasksOrder = new ArrayList<>();
        for(int c : compOrder){
            tasksOrder.addAll(comps.get(c));
        }
        System.out.println("Derived order of original tasks (after SCC compression): " + tasksOrder);

        // Build edge weights for condensation DAG (use minimal or sum? choose weight = min edge weight between Components)
        Map<Long, Long> weightMap = new HashMap<>();
        for(int u=0;u<g.n;u++){
            for(Graph.Edge e : g.adj.get(u)){
                int v = e.to;
                int cu = cond.which[u], cv = cond.which[v];
                if(cu==cv) continue;
                long key = (((long)cu)<<32) | (cv & 0xffffffffL);
                weightMap.put(key, Math.min(weightMap.getOrDefault(key, Long.MAX_VALUE/4), e.w));
            }
        }

        // Prepare adjacency of condensation DAG as List<Set<Integer>>
        List<Set<Integer>> cadj = cond.compAdj;

        // Choose source: map original source to component
        int srcComp = cond.which[g.source];
        DAGShortestPaths dsp = new DAGShortestPaths(cadj, weightMap, m);

        // Shortest
        DAGShortestPaths.Result shortest = dsp.shortestFrom(srcComp);
        System.out.println("Shortest distances from comp " + srcComp + ": " + Arrays.toString(shortest.dist));

        long best = Long.MAX_VALUE;
        int bestIdx = -1;
        for(int i=0;i<shortest.dist.length;i++){
            if(shortest.dist[i]!=Long.MAX_VALUE/4 && shortest.dist[i]<best){ best = shortest.dist[i]; bestIdx=i;}
        }
        if(bestIdx!=-1) System.out.println("One reachable with min distance idx="+bestIdx+" dist="+best);
        System.out.println("Reconstructed path: " + DAGShortestPaths.reconstruct(shortest.parent, bestIdx));

        // Longest (critical path)
        DAGShortestPaths.Result longres = dsp.longestFrom(srcComp);
        long max = Long.MIN_VALUE;
        int maxIdx = -1;
        for(int i=0;i<longres.dist.length;i++){
            if(longres.dist[i]>max){ max = longres.dist[i]; maxIdx=i;}
        }
        System.out.println("Longest distance from comp " + srcComp + " = " + max);
        System.out.println("Critical path (component indices): " + DAGShortestPaths.reconstruct(longres.parent, maxIdx));
        System.out.println("Metrics: " + m.summary());
    }
}


