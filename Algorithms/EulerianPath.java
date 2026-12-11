// time: O(V + E)
    // TLDR: just dfs essentially, with pop last / addFirst to res crinkle
// space: O(V + E)

// Eulerian Path:
    // A path that visits every EDGE exactly once.
    // NOTE: Choosing the wrong starting nodes can lead to having unreachable edges.

// Conditions for Eulerian Path:
    // i) Directed Graphs (NOTE: even ones w cycles, not necessarily DAGs, in fact, most DAGs don't even have Eulerian Path):
        // TLDR: inDeg & outDeg of nodes cannot be too drastically different
            // specifically, at most 1 node has [ outDeg = inDeg + 1 ] && at most 1 node has [ inDeg = outDeg + 1 ]
            // all other vertices have inDeg = outDeg

    // ii) Undirected Graph:
        // - Either every node has even degree OR exactly 2 vertices have odd degree

// EXAMPLE:
    /*
        2
        ^
        |
        v
    0 -> 1 -> 3 -> 4 

    - start at 0
    - dfs until curr node is stuck (no more unvisited out outneighbours)
        - at this stuck point, ADD curr node to FRONT of sol
        - backtrack

    Sol:
        [4]
        [3, 4]
        [1, 3, 4]
        [2, 1, 3, 4]
        [1, 2, 1, 3, 4]
        [0, 1, 2, 1, 3, 4]
    */

// Intuition:
    /*
    - Every node is a street intersection
    - Every edge is a one-way street that u MUST drive down ONCE

        - Every time u enter a node/intersection, u use one incoming street
        - Every time u exist a node/intersection, u use one outgoing street

    - For a middle node (intersection u just pass thru):
        - Every street coming in needs a street going out to keep moving
        - Need inDeg = outDeg
            - If not, ur stranded (more streets in than out) OR u have leftover streets u can never return to use (more streets out than in)

    - What's the the res addFirst logic when we're stuck?
        - Say we dfs 1 -> 3 -> 4
        - At 4, no out neighbours. 4 is a dead end intersection. Thus 4 must be near the end of the final path
            - Prepending 4 puts it at the TAIL of whatever gets built before it [4]
            - Backtracking to 3 prepends 3 [3,4]
            - Backtracking to 1, unexplored nei 2, exploring that finishes back at 1, prepending [1, 2, 1]
            - Backtracking to 0, finishes at front [0, 1, 2, 1, 3, 4]
    */

// Note: how to choose start & end nodes
    // - Start node/intersection: u begin there WITHOUT needing to arrive from some incoming street first. Thus need 1 extra outgoing street (outDeg = inDeg + 1)
    // - End node/intersection: u finish there WITHOUT needing to leave again. Thus need 1 extra incoming street (inDeg = outDeg + 1)


// ============================================ Ex: Leetcode Reconstruct Itinerary ============================================

// Only difference is using PQ since question asks to visit airports in samllest lexical order
class Solution {

    List<String> res = new LinkedList<>();

    private void dfs(Map<String,PriorityQueue<String>> adj, String current) {
        while(adj.containsKey(current) && !adj.get(current).isEmpty()) {
            String next = adj.get(current).poll();
            dfs(adj,next);
        }

        // !!!
        res.addFirst(current);
    }

    public List<String> findItinerary(List<List<String>> tickets) {
        // build graph
        Map<String, PriorityQueue<String>> graph = new HashMap<>();
        for(List<String> ticket : tickets) {
            String from = ticket.get(0);
            String to = ticket.get(1);

            if(!graph.containsKey(from)) graph.put(from, new PriorityQueue<>());
            graph.get(from).add(to);
        }

        // Eulerian Path is just DFS with the addFirst to res when stuck crinkle
        dfs(graph, "JFK");

        return res;
    }
}