// time: O(V * E)
// space: O(V)

// TLDR:
// Find cheapest cost from source node to ALL other nodes
// Just repeatedly test out each edge to see if the optimal costs we know leads to a new optimal cost

// Pseudocode:
    // set costs INF for each node besides starting node
    // for |V|-1 iterations: O(V)
        // for each edge: O(E)
            // update edge

// ============================== Example: ============================== 
// https://leetcode.com/problems/cheapest-flights-within-k-stops

class Solution {
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int K) {
        int[] costs = new int[n];
        Arrays.fill(costs, Integer.MAX_VALUE);
        costs[src] = 0;

        // |V|-1 iterations (usually... but K in this case to satisfy within k stops clause)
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

    // Step 2: Relax all edges |V| - 1 times. A simple
    // shortest path from src to any other vertex can
    // have at-most |V| - 1 edges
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
