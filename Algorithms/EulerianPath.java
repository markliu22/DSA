// Existence of Eulerian Path:
    // A path that visits every edge exactly once.
    // Choosing the wrong starting nodes can lead to having unreachable edges.

// Eulerian Circuit: 
    // An Eulerian Path that starts and ends on the same node.
    // If you know the graph contains an Eulerian Circuit, can start and end on any node.

// Conditions for Eulerian Path/Circuit:


// Directed Graphs (NOTE: even ones w cycles, not necessarily DAGs, in fact, most DAGs don't even have Eulerian Path):
    // Eulerian Path   : TLDR: inDeg & outDeg of nodes cannot be too drastically different
        // specifically, at most 1 node has [ outDeg = inDeg + 1 ] && at most 1 node has [ inDeg = outDeg + 1 ]
        // all other vertices have inDeg = outDeg
    // Eulerian Circuit: Every node has inDeg = outDeg

// Undirected Graph:
    // Eulerian Path   : Either every node has even degree OR exactly 2 vertices have odd degree
    // Eulerian Circuit: Every node has even degree

// ---------------------------------------------------------------------------------------------------------------------

// EX: 
// [0->1]
// [1->2]
// [1->3]
// [3->4]
// [2->1]

// start at 0, dfs, once curr node is stuck (no more unvisited outgoing edges), add curr node to FRONT of solution and backtrack
// sol:
// [4]
// [3, 4]
// [1, 3, 4]
// [2, 1, 3, 4]
// [1, 2, 1, 3, 4]
// [0, 1, 2, 1, 3, 4]

// time: O(E)

// Ex: Leetcode Reconstruct Itinerary
// Only difference is using PQ since question asks to visit airports in samllest lexical order
class Solution {
    List<String> res = new LinkedList<>();

    public List<String> findItinerary(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> graph = new HashMap<>();
        for(List<String> ticket : tickets) {
            String from = ticket.get(0);
            String to = ticket.get(1);

            if(!graph.containsKey(from)) graph.put(from, new PriorityQueue<>());
            graph.get(from).add(to);
        }

        dfs(graph, "JFK");

        return res;
    }

    public void dfs(Map<String,PriorityQueue<String>> adj, String current) {
        while(adj.containsKey(current) && !adj.get(current).isEmpty()) {
            String next = adj.get(current).poll();
            dfs(adj,next);
        }

        // !!!
        res.addFirst(current);
    }
}