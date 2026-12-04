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

// =========================== Example: Number of Islands 2 =========================== 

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
