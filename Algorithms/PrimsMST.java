// See Kruskal's

// time: O(ElogV)
// space: O(V + E)

// Prim's:
// Start with arbitrary vertex, add to MST
// Find all edges that connect curr tree to vertices not yet in tree
    // From this set, just pick the min weight edge (minHeap) & add corresponding vertex to MST
// Repeat until all vertices in MST

import java.util.*;

public class PrimsMST {
    public static int primMST(int n, List<List<int[]>> g, int startNode) {
        // min-heap storing {targetVertex, edgeWeight}, ordered by weight
        PriorityQueue<int[]> minHeap = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
        boolean[] visited = new boolean[n];

        int totalWeight = 0;
        int verticesAdded = 0;

        minHeap.add(new int[]{startNode, 0}); // arb startNode, just put weight 0

        while(!minHeap.isEmpty() && verticesAdded < n) {
            int[] curr = minHeap.poll();
            int u = curr[0], weight = curr[1];

            // skip if already in MST
            if(visited[u]) continue;

            // else, try all unvisited neighbours
            visited[u] = true;
            totalWeight += weight;
            verticesAdded++;
            for(int[] neighbor : g.get(u)) {
                if(visited[neighbor[0]]) continue;
                minHeap.add(new int[]{neighbor[0], neighbor[1]});
            }
        }
        return verticesAdded == n ? totalWeight : -1;
    }

    private static void addEdge(List<List<int[]>> g, int u, int v, int w) {
        g.get(u).add(new int[]{v, w});
        g.get(v).add(new int[]{u, w});
    }

    public static void main(String[] args) {
        int n = 4; // nodes 0-3
        List<List<int[]>> g = new ArrayList<>();
        for(int i = 0; i < n; ++i) {
            g.add(new ArrayList<>());
        }

        // add undirected, weighted edges
        // Add undirected edges: {neighbor, weight}
        addEdge(g, 0, 1, 10);
        addEdge(g, 0, 2, 6);
        addEdge(g, 0, 3, 5);
        addEdge(g, 1, 3, 15);
        addEdge(g, 2, 3, 4);

    }
}

// =============================== Leetcode: Min Cost to Connect All Points ===============================

// time: O(ElogV)
    // Note that E = N^2
// space: O(E)

// Can use Prim's
// Arbitrarily start with node 0 (can use any node, just put weight 0)
// !!! Edge weight in this case is Manhattan distance (abs diff in X + abs diff in Y)

class Solution {
    public int minCostConnectPoints(int[][] points) {
        int n = points.length;
        PriorityQueue<int[]> minHeap = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
        boolean[] visited = new boolean[n];
        int totalWeight = 0;
        int verticesAdded = 0;

        minHeap.add(new int[]{0, 0});

        while(!minHeap.isEmpty() && verticesAdded < n) {
            int[] curr = minHeap.poll();
            int node = curr[0], weight = curr[1];
            if(visited[node]) continue;

            visited[node] = true;
            totalWeight += weight;
            verticesAdded++;

            // mark as visited
            // explore all unvisited neighbors (and we choose edge w min cost)
            for(int j = 0; j < n; ++j) {
                if(visited[j]) continue;

                int edgeWeight = Math.abs(points[j][0] - points[node][0]) + Math.abs(points[j][1] - points[node][1]);
                minHeap.add(new int[]{j, edgeWeight});
            }
        }

        return verticesAdded == n ? totalWeight : -1;
    }
}
