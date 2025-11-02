package graph.dagsp;

import metrics.Metrics;
import model.Graph;

import java.util.*;


public class DAGShortestPaths {
    private final List<Set<Integer>> dagAdj;
    private final Map<Long, Long> edgeWeightMap; // key: u<<32 | v -> weight
    private final Metrics m;

    public DAGShortestPaths(List<Set<Integer>> dagAdj, Map<Long, Long> edgeWeightMap, Metrics m){
        this.dagAdj = dagAdj; this.edgeWeightMap = edgeWeightMap; this.m = m;
    }

    private long key(int u,int v){ return (((long)u)<<32) | (v & 0xffffffffL); }

    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public Result(long[] dist, int[] parent){ this.dist = dist; this.parent = parent; }
    }

    public Result shortestFrom(int src){
        int n = dagAdj.size();
        long INF = Long.MAX_VALUE/4;
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[src]=0;
        // topo order
        List<Integer> topo = topoOrder();
        boolean started=false;
        for(int u:topo){
            if(u==src) started=true;
            if(!started && dist[u]==INF) continue;
            if(dist[u]==INF) continue;
            for(int v: dagAdj.get(u)){
                long w = edgeWeightMap.getOrDefault(key(u,v), 1L);
                m.relaxations++;
                if(dist[v] > dist[u] + w){
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
        return new Result(dist,parent);
    }

    public Result longestFrom(int src){
        int n = dagAdj.size();
        long NEG = Long.MIN_VALUE/4;
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, NEG);
        Arrays.fill(parent, -1);
        dist[src]=0;
        List<Integer> topo = topoOrder();
        boolean started=false;
        for(int u:topo){
            if(u==src) started=true;
            if(!started && dist[u]==NEG) continue;
            if(dist[u]==NEG) continue;
            for(int v: dagAdj.get(u)){
                long w = edgeWeightMap.getOrDefault(key(u,v), 1L);
                m.relaxations++;
                if(dist[v] < dist[u] + w){
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
        return new Result(dist,parent);
    }

    private List<Integer> topoOrder(){
        // simple Kahn on dagAdj
        int n = dagAdj.size();
        int[] indeg = new int[n];
        for(int u=0;u<n;u++) for(int v:dagAdj.get(u)) indeg[v]++;
        Deque<Integer> q = new ArrayDeque<>();
        for(int i=0;i<n;i++) if(indeg[i]==0) q.add(i);
        List<Integer> order=new ArrayList<>();
        while(!q.isEmpty()){
            int u=q.removeFirst();
            order.add(u);
            for(int v:dagAdj.get(u)) { if(--indeg[v]==0) q.add(v); }
        }
        return order;
    }

    public static List<Integer> reconstruct(int[] parent, int target){
        if(target<0) return List.of();
        LinkedList<Integer> path = new LinkedList<>();
        int cur = target;
        while(cur!=-1){
            path.addFirst(cur);
            cur = parent[cur];
        }
        return path;
    }
}
