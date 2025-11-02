package graph.scc;

import model.Graph;
import metrics.Metrics;

import java.util.*;


public class TarjanSCC {
    private final Graph g;
    private final int n;
    private final int[] disc, low;
    private final boolean[] inStack;
    private final Deque<Integer> stack = new ArrayDeque<>();
    private int time = 0;
    private final List<List<Integer>> comps = new ArrayList<>();
    private final Metrics m;

    public TarjanSCC(Graph g, Metrics m){
        this.g = g; this.n = g.n; this.m = m;
        disc = new int[n]; Arrays.fill(disc, -1);
        low = new int[n];
        inStack = new boolean[n];
    }

    public List<List<Integer>> run(){
        m.start();
        for(int i=0;i<n;i++){
            if(disc[i]==-1) dfs(i);
        }
        return comps;
    }

    private void dfs(int u){
        disc[u] = low[u] = time++;
        m.dfsVisits++;
        stack.push(u); inStack[u]=true;
        for(Graph.Edge e : g.adj.get(u)){
            m.dfsEdges++;
            int v = e.to;
            if(disc[v]==-1){
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if(inStack[v]){
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if(low[u]==disc[u]){
            List<Integer> comp = new ArrayList<>();
            while(true){
                int w = stack.pop();
                inStack[w]=false;
                comp.add(w);
                if(w==u) break;
            }
            comps.add(comp);
        }
    }


    public static class Condensation {
        public final int compCount;
        public final List<Set<Integer>> compAdj;
        public final int[] which; // node -> component
        public Condensation(int compCount, List<Set<Integer>> compAdj, int[] which){
            this.compCount = compCount; this.compAdj = compAdj; this.which = which;
        }
    }

    public Condensation buildCondensation(List<List<Integer>> comps, Graph g){
        int c = comps.size();
        int[] which = new int[g.n];
        for(int i=0;i<c;i++){
            for(int v : comps.get(i)) which[v]=i;
        }
        List<Set<Integer>> cadj = new ArrayList<>();
        for(int i=0;i<c;i++) cadj.add(new HashSet<>());
        for(int u=0;u<g.n;u++){
            for(Graph.Edge e : g.adj.get(u)){
                int v=e.to;
                int cu=which[u], cv=which[v];
                if(cu!=cv) cadj.get(cu).add(cv);
            }
        }
        return new Condensation(c, cadj, which);
    }
}
