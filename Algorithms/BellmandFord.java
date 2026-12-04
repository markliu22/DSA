// time: O(V * E)
// space: O(V)

// TLDR:
// Find cheapest cost from source node to ALL other nodes
// Just repeatedly test out each edge to see if the optimal costs we know leads to a new optimal cost

// Pseudocode:
    // set costs INF for each node besides starting node
    // for V-1 iterations: O(V)
        // for each edge: O(E)
            // update edge

// In depth:
/*
- Directed graph, starting vertex src
- Every edge has weight (can be negative)
- Want: for every node, shortest path from src
- Whole algorithm built upon one operation: relaxation
    - Say we have a current guess for distance to u (dist[u])
    - We also have edge u to v with weight w
    - We have a concrete path to v
        - Go to v through the way we already know, then take that edge
            - dist[u] + w
        - If this is smaller than our current guess for distance to v, update that guess
    - At start, dist[src] = 0 and every other dist is INF, then we relax every edge over and over
- *** Why would repeating this simple step ever guarantee the true shortest paths ?? ***
- Intuition (ignore cycles for a sec):
    - Any shortest path that is worth taking is SIMPLE (that is, it does NOT repeat a vertex)
    - Why? If a path repeats a vertex, it contains a cycle
    - If the cycle has positive total weight, removing it makes the path shorter, so the original couldn't be the shortest
    - If the cycle has 0 weight, removing it does not change the length
    - As long as there is no negative cycle reachable on the way, there is always a shortest path that is simple
    - A simple path in a graph w V vertices has at most V-1 edges

- This V-1 is crucial
- Think in rounds
- One round means relaxing every edge once in any order
- Claim: After i rounds, dist[v] is exactly the length of shortest path from src to v, that uses at most i edges
- Proof by Induction:
    - 0 rounds: dist[src] = 0 and everything else is INF. This is correct for paths with 0 edges, only src is reachable, dist to itself is 0
    - Inductive step:
        - Assume the claim is true after i rounds
        - Look at vertex v, look at its best path that uses at most i+1 edges
        - Split that path at its last edge, say u->v, and everythign before that is a path from src to u using at most i edges
        - By optimal substructure, that prefix must be itself be a shortest path to u using at most i edges
        - If there were a shorter way to reach u, you could splice it in and get a shorter path to v, contradicting that our path to v was optimal
        - By the induction hypothesis, after i rounds, dist[u] already equals length of that prefix
        - So in round i+1, when we relax that edge u->v, we will consider dist[u] + w, which is exactly the length of this optimal path to v
        - So dist[v] will become AT MOST that good

- That is, analyzing what happens pass by pass when we relax all edges in every pass:
- After pass 1: every vertex reachable in 1 edge from src has its shortest 1 edge distance locked in
- After pass 2: every vertex reachable in AT MOST 2 edges from src has its shortest distance locked in from pass 1
- ...
- After pass k: every vertex reachable in AT MOST k edges from src has its shortest distance locked in
- After pass V-1: every simple path has at most V-1 edges, so *every* reachable vertex is guaranteed to have its true shortest path distance


- How about Negative Edges, Negative Cycles?
- Negative edge weights: Bellman Ford handles it fine because it never assumes 'adding an edge increases cost' (unlike)
  Dijkstra's which relies on non-negative weights to greedily finalize vertices
- Negative cycles: if there's a cycle whose edge weights sum < 0 and u can reach from s, then you can just loop around
 that cycle infinitely and drive path cost down to -INF. Like finding an infinite money glitch
    - In this case, there's no well-defined shortest simple path; a path can keep improving on the V-th edge relaxation forever
    - This why, standard Bellman-Ford often runs a V-th pass (additional check after V-1 passes)
        - If any edge u->v can still be relaxed (dist[u] + w < dist[v]), we've detected a negative-weight cycle

- Passes 1 thru V-1: compute shortest paths (assuming no negative cycles)
- Pass V: check if an edge can still be improved. If yes, contains negative cycle. If no, If no, every shortest distance is settled and there is no reachable negative cycle.
*/

// ============================== Example: ============================== 
// https://leetcode.com/problems/cheapest-flights-within-k-stops

class Solution {
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int K) {
        int[] costs = new int[n];
        Arrays.fill(costs, Integer.MAX_VALUE);
        costs[src] = 0;

        // V-1 iterations (usually... but K in this case to satisfy within k stops clause)
        for(int i = 0; i <= K; ++i) {
            // for each edge
            int[] tmpCosts = Arrays.copyOf(costs, costs.length);
            for(int[] flight : flights) {
                // update edge cost
                int from = flight[0], to = flight[1], price = flight[2];
                if(costs[from] == Integer.MAX_VALUE) continue;

                tmpCosts[to] = Math.min(tmpCosts[to], costs[from] + price);
            }
            costs = tmpCosts;
        }
        return costs[dst] == Integer.MAX_VALUE ? -1 : costs[dst];
    }
}


// ============================== Example: ==============================
// https://leetcode.com/problems/maximize-amount-after-two-days-of-conversions/
class Solution {
public:
    void bellman(unordered_map<string, double>& best, vector<vector<string>>& pairs, vector<double>& rates) {
        for(int relax_iterations = 0; relax_iterations < pairs.size(); ++relax_iterations) {
            for(int i = 0; i < pairs.size(); ++i) {
                int fromCurrency = pairs[i][0];
                int toCurrency = pairs[i][1];
                best[toCurrency] = max(best[toCurrency], best[fromCurrency] * rates[i]);
                best[fromCurrency] = max(best[fromCurrency], best[toCurrency] / rates[i]); 
            }
        }
    }

    double maxAmount(string initialCurrency, vector<vector<string>>& pairs1, vector<double>& rates1, vector<vector<string>>& pairs2, vector<double>& rates2) {
        unordered_map<string, double> best; 
        best[initialCurrency] = 1;
        bellman(best, pairs1, rates1);
        bellman(best, pairs2, rates2);
        return best[initialCurrency];
    }
};


// ============================== Hackerrank Example: ============================== 
void BellmanFord(Graph graph, int src) {
    int V = graph.V, E = graph.E;
    int dist[] = new int[V];

    // Step 1: Initialize distances from src to all
    // other vertices as INFINITE
    for (int i = 0; i < V; ++i)
        dist[i] = Integer.MAX_VALUE;
    dist[src] = 0;

    // Step 2: Relax all edges V - 1 times. A simple
    // shortest path from src to any other vertex can
    // have at-most V - 1 edges
    for (int i = 1; i < V; ++i) {
        for (int j = 0; j < E; ++j) {
            int u = graph.edge[j].src;
            int v = graph.edge[j].dest;
            int weight = graph.edge[j].weight;
            if (dist[u] != Integer.MAX_VALUE
                && dist[u] + weight < dist[v])
                dist[v] = dist[u] + weight;
        }
    }

    // Step 3: check for negative-weight cycles. The
    // above step guarantees shortest distances if graph
    // doesn't contain negative weight cycle. If we get
    // a shorter path, then there is a cycle.
    for (int j = 0; j < E; ++j) {
        int u = graph.edge[j].src;
        int v = graph.edge[j].dest;
        int weight = graph.edge[j].weight;
        if (dist[u] != Integer.MAX_VALUE
            && dist[u] + weight < dist[v]) {
            System.out.println(
                "Graph contains negative weight cycle");
            return;
        }
    }
}
