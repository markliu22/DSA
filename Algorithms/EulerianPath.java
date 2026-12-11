// time: O(V + E)
    // TLDR: just DFS, with addFirst to res when stuck crinkle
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

// time: O(ElogE)
    // Eulerian Path just DFS w addFirst to res when stuck crinkle
    // V = num unique airports (at most E + 1)
    // E = tickets.size()
// space: O(V + E)

// Regular Eulerian Path except:
    // i) gotta use pq during dfs exploration b/c need res in lexical order
    // ii) don't gotta worry about Eulerian Path start node calculation b/c says to start at node "JFK"

class Solution {
    List<String> res = new LinkedList<>();

    private void dfs(Map<String, PriorityQueue<String>> g, String curr) {
        if(!g.containsKey(curr)) {
            res.addFirst(curr); // we have no outneighbours, we're the end node
            return;
        }

        // have outneighbours to explore
        PriorityQueue<String> outNeighbors = g.get(curr);
        while(!outNeighbors.isEmpty()) {
            dfs(g, outNeighbors.poll());
        }

        res.addFirst(curr); // we've explored all outneighbours, stuck, addFirst to res
    }

    public List<String> findItinerary(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> g = new HashMap<>();
        for(List<String> ticket : tickets) {
            String from = ticket.get(0), to = ticket.get(1);
            if(!g.containsKey(from)) g.put(from, new PriorityQueue<>());

            g.get(from).add(to);
        }

        dfs(g, "JFK");

        return res;
    }    
}

// ============================================ Ex: Leetcode Valid Arrangement of Pairs ============================================

// time: O(V + E)
// space: O(V + E)

// Just Eulerian Path (DFS w addFirst path when stuck crinkle) but also:
    // need to convert consecutive nodes into pairs, return list

class Solution {
    List<Integer> path = new LinkedList<>();

    private void dfs(Map<Integer, Deque<Integer>> g, int curr) {
        if(!g.containsKey(curr)) {
            path.add(curr); // we have no outNeighbours, we're the end node
            return;
        }

        // else, have outNeighbours to explore
        Deque<Integer> outNeighbours = g.get(curr);
        while(!outNeighbours.isEmpty()) {
            dfs(g, outNeighbours.pollFirst());
        }

        path.addFirst(curr); // we've explored all outNeighbours, stuck, addFirst to path
    }

    public int[][] validArrangement(int[][] pairs) {
        Map<Integer, Deque<Integer>> g = new HashMap<>();
        Map<Integer, Integer> inDeg = new HashMap<>(); 
        Map<Integer, Integer> outDeg = new HashMap<>();

        // build graph
        for(int[] pair : pairs) {
            int from = pair[0], to = pair[1];

            if(!g.containsKey(from)) g.put(from, new ArrayDeque<>());
            g.get(from).addLast(to);

            inDeg.put(to, inDeg.getOrDefault(to, 0) + 1);
            outDeg.put(from, outDeg.getOrDefault(from, 0) + 1); 
        }

        // Eulerian Path, we care about particular start node (need condition outDeg = inDeg + 1)
        int start = pairs[0][0];
        for(int node : outDeg.keySet()) {
            int outDegCount = outDeg.get(node);
            int inDegCount = inDeg.getOrDefault(node, 0);

            if(outDegCount == inDegCount + 1) {
                start = node;
                break;
            }
        }

        dfs(g, start);

        // build res
        int[][] res = new int[pairs.length][2];
        List<Integer> nodes = new ArrayList<>(path);
        for(int i = 0; i < pairs.length; ++i) {
            res[i][0] = nodes.get(i);
            res[i][1] = nodes.get(i + 1);
        }
        return res;
    }
}