package graph.scc.topo;

import metrics.Metrics;

import java.util.*;


public class TopologicalSorter {
    private final List<Set<Integer>> adj;
    private final Metrics m;

    public TopologicalSorter(List<Set<Integer>> adj, Metrics m){
        this.adj = adj; this.m = m;
    }

    public List<Integer> kahn(){
        int n = adj.size();
        int[] indeg = new int[n];
        for(int u=0;u<n;u++){
            for(int v: adj.get(u)) indeg[v]++;
        }
        Deque<Integer> q = new ArrayDeque<>();
        for(int i=0;i<n;i++) if(indeg[i]==0){ q.add(i); m.kahnPushes++; }
        List<Integer> order = new ArrayList<>();
        while(!q.isEmpty()){
            int u = q.removeFirst(); m.kahnPops++;
            order.add(u);
            for(int v: adj.get(u)){
                indeg[v]--;
                if(indeg[v]==0){ q.add(v); m.kahnPushes++; }
            }
        }
        if(order.size()!=n) throw new IllegalStateException("Graph not DAG (cycle in condensation?)");
        return order;
    }
}
