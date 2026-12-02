// ref: https://leetcode.com/problems/design-hashmap/discuss/1097755/JS-Python-Java-C%2B%2B-or-(Updated)-Hash-and-Array-Solutions-w-Explanation
// ref: https://stackoverflow.com/questions/31112852/how-stdunordered-map-is-implemented

#include <iostream>
using namespace std;

struct Node {
public:
	int key;
	int val;
	Node *next;
	Node(int k, int v, Node *n): key{k}, val{v}, next{n} {}
};

class HashMap {
public:
	const static int size = 19997;
	// Choose a prime num slighly above problem's max call count of 10^4.
	// Using a prime num bucket count helps distribute keys more evenly.
	// Prime bucket count intuition (key % M):
		// If key and M share a factor g > 1, key % M is always a multiple of g,
		// restricting keys to a subset of buckets and causing pileups.
		// Example with even keys (0, 2, 4, 6, 8, 10, 12...):
		// - M = 6 (composite): shares factor 2 -> hits {0, 2, 4}, skips {1, 3, 5}.
		// - M = 7 (prime): coprime with 2 -> cycles through {0, 2, 4, 6, 1, 3, 5}, hitting all buckets.
		// For stepped keys (a + k*d), cycle length is M / gcd(d, M). A prime M is coprime
		// with any non-multiple step d, maximizing full-table cycling (heuristic, not a cure-all).

	const static int mult = 12582917; 
	// Mult by a large num mixes bits before taking % size, which helps consecutive/patterned keys land in different buckets instead of adjacent ones

	// array of linked lists (Node pointers)
	Node *data[size];

	int hash(int key) {
		return (int)((long)key * mult % size);
	}

	void put(int key, int val) {
		// remove prev val at this key
		remove(key);
		// get hash/index from this key
		int h = hash(key);
		// create new node, set next node as the linked list at this hash/index
		Node *node = new Node(key, val, data[h]);
		data[h] = node;
	}

	int get(int key) {
		int h = hash(key);
		Node *node = data[h]; // get linked list at this hash/index
		while(node != NULL) { // keep traversing until the keys match
			if(node->key == key) return node->val;
			node = node->next;
		}
		return -1;
	}

	void remove(int key) {
		int h = hash(key);
		Node *node = data[h];
		if(node == NULL) return;
		if(node->key == key) data[h] = node->next;
		else {
			while(node->next != NULL) {
				if(node->next->key == key) {
					node->next = node->next->next;
					return;
				}
				node = node->next;
			}
		}
	}
};

/*
int main() {
	HashMap map;
	map.put(1, 1);
	cout << map.get(1) << endl;
}
*/

/*
Idea:
The "easy" solution for this problem is simply to create an array large enough to accommodate the entire 
range of keys. This would seem to be the intended first solution, since the range of allowed keys is 
non-negative and constrained to 10^6, which is not unmanageable.

While this is probably the correct answer for an easy problem, it doesn't really get to the heart of what
a hashmap really is. Hashmaps were created to speed up the lookup time of data to a hopefully O(1) time.
Arrays do this naturally with index lookups, but it becomes more complicated if you're trying to look up
an entry by some other non-index value instead.

We can see from the basic solution here that its easy enough to mimic a key lookup if the keys themselves
are integers that are constrained enough to act as their own indexes. But what if they're not? Or what if
they're some other data type, like strings?

Surprisingly, the idea in that case is somewhat similar. We can still use an Array to store the data, but
we must first find a way to transform the key into an index. For that, we look to a hashing function. Hashing
functions exist to convert data into a randomized, but reproduceable, integer version of themselves.

In this case, we can use a hashing function to convert the key into an integer within the bounds of our hashmap
array's index range. In an ideal situation, that would allow us to reduce the size of the hashmap array to the
maximum number of entries, which is 10^4. Unfortunately, however, it's always possible for collisions to exist
when two keys devolve to the same integer via the hashing function.

To deal with collisions, we can just make each of our hashmap array's elements a linked list. This will allow us
to treat them like a simple stack, where we look first at the most recently added node and then move to the
next until we find the correct key.

Since navigating a linked list will drop our lookup time past O(1), the goal of a good hashing function is to
randomize the keys' hashes enough to limit collisions as much as possible for a given hashmap array size, thus
keeping down the average lookup time complexity.

Therefore, the size of our hashmap array should probably be at least equal to the number of entries. Increasing
the size of the hashmap array will naturally reduce collisions (and therefore time complexity) at the expense
of space complexity, and vice versa. The tradeoff is highly dependent on the quality of the hashing function.

There are many, many hashing functions out there, but for this problem we'll use a very simple multiplicative
hashing function utilizing a large prime multiplier and then modulo the result to the desired size (also a prime)
of our hashmap array. This should hopefully result in an even distribution of the entries throughout the hashmap
array.

The get() method is fairly easy, then. We just hash() our key, access the corresponding bucket in our hashmap array
(data), and navigate through the linked list (if necessary) and return the correct val, or -1 if the key is not found.

For the put() method, we should first remove() any earlier instance of that key to avoid chaining multiple versions
of a key definition in our linked list. Then we simply form a new ListNode at the head of the proper hashmap bucket,
pushing any others back.

The remove() method will be similar to the get() method, except that we need to find and stitch together the nodes
on either side of the node that matches the key, removing it from the linked list entirely.

Implementation:
Python has deque and Java has LinkedList that can do the work of the linked list management, but it comes at the cost
of efficiency. In this case, it's not really worth using over a custom ListNode class implementation.
*/