// 1. UF Naive:
//    Find: O(n) worst case
//    Union: O(n) worst case
//    Problem:
//        Arbitrarily joining roots can produce linear trees (essentially a 
//        linked list), degrading lookups to O(n).

    // O(n) worst case
    int find(int i) {
        if(parent[i] == i) return i;
        return find(parent[i]); 
    }

    // O(n) because it depends on find
    void unite(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if(rootI != rootJ) parent[rootI] = rootJ;
    }


// =============================================================================
// 2. UF with Union by Rank (alone):
//    Find: O(log n) worst case
//    Union: O(log n) worst case
//    Problem It Solves:
//        Prevents creation of deep, unbalanced trees.
//    How It Works:
//        - Rank is a strict upper bound on tree height.
//        - When uniting, the root of the smaller tree (LOWER rank) is always
//          attached directly under the root of the larger tree (HIGHER rank).
//        - Tree height only increases when merging two trees of IDENTICAL rank.
//        - A tree of rank 'k' requires at least 2^k nodes. Thus, the maximum 
//          tree height is strictly capped at O(log n).

    // O(log n) guaranteed worst-case height
    int find(int i) {
        if(parent[i] == i) return i;
        return find(parent[i]);
    }

    // O(log n)
    void unite(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if(rootI != rootJ) {
            if(rank[rootI] < rank[rootJ]) parent[rootI] = rootJ;
            else if(rank[rootI] > rank[rootJ]) parent[rootJ] = rootI;
            else {
                parent[rootI] = rootJ;
                rank[rootJ]++;
            }
        }
    }


// =============================================================================
// 3. UF with Path Compression (alone):
//    Find: O(log n) amortized
//    Union: O(log n) amortized
//    Problem It Solves:
//        Standard lookup paths can become redundantly long when repeatedly
//        searching for deep leaf nodes.
//    How It Works:
//        - Dynamic read-time optimization.
//        - During the find(i) recursion, once the absolute root is resolved,
//          we rewrite the parent pointers of EVERY node visited along the path
//          to point directly to that absolute root.
//        - Subsequent lookups for these intermediate nodes run in O(1) time.

    // O(log n) amortized lookup
    int find(int i) {
        if(parent[i] == i) return i;
        
        int root = find(parent[i]);
        parent[i] = root; // assign to abs root
        return root;
    }

    void unite(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if(rootI != rootJ) parent[rootI] = rootJ;
    }


// =============================================================================
// 4. Union with BOTH Path Compression and Union by Rank:
//    Find: O(α(n)) amortized
//    Union: O(α(n)) amortized
//    Details:
//        - α(n) is the inverse Ackermann function.
//        - α(n) grows extremely slowly. For all practical values of n (even
//          up to 2^65536), α(n) is at most 4.
//        - Because of this, the union & find operations are described as 
//          "nearly constant time" in practice.

    // O(α(n)) -> Effectively O(1) amortized
    int find(int i) {
        if(parent[i] == i) return i;
        
        int root = find(parent[i]);
        parent[i] = root; // assign to abs root
        return root;
    }

    // O(α(n)) -> Effectively O(1) amortized
    void unite(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if(rootI != rootJ) {
            // Union by Rank
            if(rank[rootI] < rank[rootJ]) parent[rootI] = rootJ;
            else if(rank[rootI] > rank[rootJ]) parent[rootJ] = rootI; 
            else {
                parent[rootI] = rootJ;
                rank[rootJ]++;
            }
        }
    }


// =========================== Full Class Implementation ===========================

import java.util.ArrayList;
import java.util.List;

class UnionFind {
    private final int[] parent;
    private final int[] rank;

    public UnionFind(int n) {
        parent = new int[n];
        rank = new int[n];
        for(int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
        }
    }

    // Option 1: Find with full path compression
    // Splitting assignments keeps the recursive trace clean and readable.
    public int findRecursive(int p) {
        if(p == parent[p]) return p;
        int root = findRecursive(parent[p]);
        parent[p] = root; // Path Compression
        return root;
    }

    // Option 2: Find with Path Halving
    // Benefit is O(1) extra auxiliary stack space.
    // Makes every node point to its grandparent, shortening the path by half.
    public int findIterative(int p) {
        while (p != parent[p]) {
            parent[p] = parent[parent[p]];
            p = parent[p];
        }
        return p;
    }

    // Default find (using the recursive version for maximum flattening)
    public int find(int p) {
        return findRecursive(p);
    }

    // Returns true if we merged 2 disjoint components, false otherwise
    public boolean union(int p, int q) {
        int rootP = find(p);
        int rootQ = find(q);
        if(rootP == rootQ) return false;

        // Attach smaller tree (lower rank) to larger tree (higher rank)
        if(rank[rootP] < rank[rootQ]) parent[rootP] = rootQ;
        else if(rank[rootP] > rank[rootQ]) parent[rootQ] = rootP;
        else {
            parent[rootQ] = rootP;
            rank[rootP]++;
        }
        return true;
    }
}

// =========================== Example: Leetcode Number of Islands 2 =========================== 

public List<Integer> numIslands2(int m, int n, int[][] positions) {
    List<Integer> res = new ArrayList<>(positions.length);
    UnionFind uf = new UnionFind(m * n);
    
    // Performance Optimization: Using a flat boolean array instead of a 
    // HashSet drops boxing overhead and guarantees O(1) lookup times.
    boolean[] isLand = new boolean[m * n];
    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    int numIslands = 0;

    for(int[] pos : positions) {
        int curX = pos[0];
        int curY = pos[1];
        int p = curX * n + curY; // Flat mapping

        // Duplicate position check
        if(isLand[p]) {
            res.add(numIslands);
            continue;
        }

        isLand[p] = true;
        numIslands++; // Increment islands count initially

        for(int[] dir : dirs) {
            int X = curX + dir[0];
            int Y = curY + dir[1];
            int q = X * n + Y; // Neighbor flat mapping

            if(X < 0 || X >= m || Y < 0 || Y >= n) continue;
            if(!isLand[q]) continue; // Only perform union with valid islands

            // If these islands were originally separate, connect them now
            if(uf.union(p, q)) {
                numIslands--;
            }
        }
        res.add(numIslands);
    }
    return res;
}

// =========================== Example: Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree =========================== 

// time: O(ElogE + E^2)
    // where E = edges.length
// space: O(E + V)
    // where V = n given

// weighted - check
    // undirected - check
        // connected - check
            // wants MST - check
                // Thus use Kruskal's (UnionFind) or Prim's (minHeap)

// 1) critical means deleting edge would increase MST total weight
// 2) pseudo-crit means a critical edge that can appear in *some* MST but not all
// ==== Rewording ====
// 1) edge is crit iff all MST w/out this edge will hafve larger costs than the min cost
// 2) edge is pseudo-crit if regardless of whether we use/dont use this edge, we *always* find MST

// Thus, it follows that we test every edge
// i) Test removing this edge & find MST. If cost increase, it's crit
// ii) Else, we know it's not crit, but still need to test for pseudo-crit. Pick this edge (forcefully) for MST.
    // If still leads to optimal MST, it's pseudo-crit
    // Otherwise, useless edge

class UnionFind {
    int[] parent;
    int[] rank;

    public UnionFind(int n) {
        parent = new int[n];
        rank = new int[n];
        for(int i = 0; i < n; ++i) {
            parent[i] = i;
        }
    }

    public int find(int i) {
        if(parent[i] == i) return parent[i];
        int absRoot = find(parent[i]);
        parent[i] = absRoot;
        return parent[i];
    }

    public boolean unite(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if(rootI == rootJ) return false;

        if(rank[rootI] < rank[rootJ]) parent[rootI] = rootJ;
        else if(rank[rootI] > rank[rootJ]) parent[rootJ] = rootI;
        else {
            parent[rootJ] = rootI;
            rank[rootI]++;
        }

        return true;
    }
}

class Solution {
    // MST using Kruskal's (UF)
    private int buildMST(int n, int[][] edges, int[] pick, int[] skip) {
        UnionFind uf = new UnionFind(n);
        int cost = 0;
        int edgesUsed = 0;

        // !!!
        // Force pick an edge first if specified
        if(pick != null) {
            uf.unite(pick[0], pick[1]);
            cost += pick[2];
            edgesUsed++;
        }

        // Then normal Kruskal's
        for(int[] edge : edges) {
            if(edge == skip) continue;

            if(uf.unite(edge[0], edge[1])) {
                cost += edge[2];
                edgesUsed++;
            }
        }

        return edgesUsed == n - 1 ? cost : Integer.MAX_VALUE;
    }


    public List<List<Integer>> findCriticalAndPseudoCriticalEdges(int n, int[][] edges) {
        List<Integer> criticals = new ArrayList<>();
        List<Integer> pseudos = new ArrayList<>();

        int numEdges = edges.length;

        // 1) pack each edge with its OG index (cuz we sorting later) - [u, v, weight, ogIdx]
        int[][] extendedEdges = new int[numEdges][4];
        for(int i = 0; i < numEdges; ++i) {
            extendedEdges[i][0] = edges[i][0];
            extendedEdges[i][1] = edges[i][1];
            extendedEdges[i][2] = edges[i][2]; 
            extendedEdges[i][3] = i;
        }

        // 2) sort edges by weight
        Arrays.sort(extendedEdges, (a, b) -> Integer.compare(a[2], b[2]));

        // 3) Find baseline MST cost
        int minCost = buildMST(n, extendedEdges, null, null);

        // 4) Now can classify each edge
        for(int i = 0; i < numEdges; ++i) {
            int[] curr = extendedEdges[i];
            int ogIdx = curr[3];

            // Test A) skip this edge & see if MST cost increases
            int costWithout = buildMST(n, extendedEdges, null, curr);
            if(costWithout > minCost) {
                // del this edge increases MST cost, thus is critical
                criticals.add(ogIdx);
            } else {
                // Test B) force  this edge & see if we can still build a valid MST of minCost
                int costWith = buildMST(n, extendedEdges, curr, null);
                if(costWith == minCost) {
                    // Already established it's not critical
                    // Now we know that forcefully using it still leads to optimal MST. Thus pseudo-crit
                    pseudos.add(ogIdx);
                }
            }
        }

        return Arrays.asList(criticals, pseudos);
    }
}
