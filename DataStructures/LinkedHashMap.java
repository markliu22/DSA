// TODO: do this and LinkedHashSet (just a wrapper around LinkedHashMap)

// TLDR:
// Just a HashMap (same time complexities O(1) get/put/add/remove) but with predictable iteration order
// By default, iteration order is just insertion order

// Use when:
// You need to deduplicate input / maintain insertion order of unique keys in O(n)
    // instead of O(nlogn) with TreeSet / TreeMap

/*
HashMap / HashSet
   Time:  O(1) avg (lookup / insert / delete)
   Order: Unpredictable (changes on resize)
   Trait: Fastest raw hash operations; use when order doesn't matter.

LinkedHashMap / LinkedHashSet
   Time:  O(1) avg (lookup / insert / delete)
   Order: Insertion order (or access order for LinkedHashMap if accessOrder=true)
   Trait: Preserves arrival/access order without paying O(log n) tree cost.

TreeMap / TreeSet
   Time:  O(log n) (lookup / insert / delete)
   Order: Sorted order (Comparable or Comparator)
   Trait: Supports range queries (floorKey, subMap, etc.) and sorted iteration.
*/
