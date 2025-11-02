package model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.*;

/**
 * Graph representation for directed graphs with edge weights.
 */
public class Graph {
    public final int n;
    public final boolean directed;
    public final List<List<Edge>> adj;
    public final int source;
    public final String weightModel;

    public static class Edge {
        public final int to;
        public final long w;
        public Edge(int to, long w){ this.to = to; this.w = w; }
    }

    public Graph(int n, boolean directed, int source, String weightModel){
        this.n = n; this.directed = directed; this.source = source; this.weightModel = weightModel;
        adj = new ArrayList<>(n);
        for(int i=0;i<n;i++) adj.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, long w){
        adj.get(u).add(new Edge(v,w));
        if(!directed) adj.get(v).add(new Edge(u,w));
    }

    public static Graph fromJson(File f) throws Exception{
        ObjectMapper M = new ObjectMapper();
        JsonNode root = M.readTree(f);
        boolean directed = root.path("directed").asBoolean(true);
        int n = root.path("n").asInt();
        int source = root.path("source").asInt(0);
        String weightModel = root.path("weight_model").asText("edge");
        Graph g = new Graph(n, directed, source, weightModel);
        for(JsonNode e : root.path("edges")){
            int u = e.path("u").asInt();
            int v = e.path("v").asInt();
            long w = e.path("w").asLong(1);
            g.addEdge(u,v,w);
        }
        return g;
    }
}
