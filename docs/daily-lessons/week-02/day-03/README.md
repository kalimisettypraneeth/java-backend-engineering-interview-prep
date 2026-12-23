---
title: 'Day 8 — Sets, ordering and comparator contracts'
---

# Day 8 of 80 — HashSet, LinkedHashSet, TreeSet, Comparable and Comparator

Wednesday, December 23, 2026 | Week 2 | Java 21 | Assigned, not learner-confirmed complete.

| Activity | Minutes |
|---|---:|
| Core reading | 55 |
| Wallet reconciliation lab | 45 |
| DSA | 55 |
| Interview revision | 25 |

[Java source](SetPlayground.java) · [Explained solutions](solutions.md)

## 1. Why uniqueness is a separate abstraction

A list answers questions about position. A map answers questions about the value associated with a key. A set answers whether an element belongs to a collection. Imagine a payment reconciliation service receiving a batch of identifiers from a gateway. A retry can cause the same identifier to appear multiple times. If the goal is to identify distinct identifiers, storing every occurrence and then repeatedly searching the list is unnecessary. A set expresses that requirement directly. It also makes the operation of checking and recording membership easy to read: the boolean returned by add indicates whether the collection changed. This is useful for detecting duplicates without an additional contains call.

A mathematical set has no multiplicity. The Java Set interface models this property through equality, not through a requirement that objects have unique memory addresses. Two separately allocated strings containing the same characters are equal. A set of strings should treat them as one logical element. Conversely two different identifiers can have identical hash codes and still be distinct elements. This is the same distinction between hash routing and equality that we studied yesterday. The set does not magically discover business identity: the application must choose an appropriate element type and define equality accordingly.

For example, a transaction record containing an ID and amount has record-generated equality over both components. If the same ID arrives with a different amount, the two records are unequal. A HashSet of records would keep both, which might be incorrect for duplicate payment detection. A Set of IDs detects the repeated identifier, but cannot tell whether the payload changed. A Map from ID to immutable payload is the better abstraction when conflicting retries must be detected. This illustrates a fundamental engineering decision: choose the identity model before choosing the collection. A data structure cannot compensate for a poorly specified business invariant.

The Set interface does not promise a particular iteration order or performance. HashSet, LinkedHashSet and TreeSet add different properties. All three are mutable and ordinary instances are not synchronized. Some sets reject null or unsupported operations. Code that accepts an arbitrary Set should not assume every implementation permits add, remove or null. A factory such as Set.of produces an unmodifiable set, rejects null and rejects duplicate arguments rather than silently collapsing them. Set.copyOf produces an unmodifiable set from a collection, collapsing equal elements, and does not guarantee preservation of encounter order. Neither operation deeply freezes mutable element objects.

## 2. HashSet: membership through hashing

HashSet is implemented using a HashMap. In the OpenJDK implementation, elements are map keys and a shared placeholder object is used as the associated value. The placeholder is not part of the public Set interface. The practical consequence is that the machinery we studied in HashMap applies to HashSet: a hash selects a candidate bucket, and equality identifies the matching element. There is no need to store a separate application value.

Consider adding the strings "Aa" and "BB". Both have hash code 2112, but their characters differ. HashSet must retain both. Adding another string equal to "Aa" returns false, because the existing element already represents that equality class. A collision alone does not mean duplication. The hash table may organize colliding keys into linked or tree bins, depending on implementation and circumstances. The important API-level fact is that membership relies on the equality contract and expected efficient hashing, not a promise about a particular internal node layout.

```text
add("Aa") -> hash 2112 -> candidate bucket -> insert
add("BB") -> hash 2112 -> same bucket -> unequal -> insert
add("Aa") -> hash 2112 -> same bucket -> equal -> unchanged
```

Expected constant-time basic operations depend on good hash distribution and reasonably cheap equality and hashing. Resizing can make an individual insertion expensive. Iteration over HashSet can cost proportional to size plus backing capacity, so allocating a very sparse table can hurt traversal even if lookup remains efficient. The API permits one null element. Never rely on a HashSet's observed iteration order: it may look stable for a small example but change after insertion, resizing, a different hash implementation or a JDK change.

A mutable key defect is especially subtle. Suppose an object has an ID field used in equals and hashCode. After insertion, changing that field can change the bucket a future lookup selects. The stored entry is not automatically relocated. Even if the same reference is passed to contains, the search may fail. Iteration may still show the object, leading developers to believe the set is corrupt. The actual error is changing identity while the object is stored. Prefer immutable IDs and records whose equality-relevant components are themselves stable. A record containing a mutable list is not automatically a safe key.

In a backend service, a HashSet is appropriate for deduplicating a bounded batch, tracking visited graph nodes or checking membership in a fixed allowlist. It is not an unlimited cache. An unbounded set of request identifiers retains memory indefinitely and can be abused by clients sending distinct IDs. Bound batch sizes and retention; monitor heap occupancy and allocation. An in-memory set also disappears on restart and is not shared across service replicas. Durable idempotency requires a persistent uniqueness constraint or equivalent atomic shared mechanism, together with payload validation and appropriate transaction semantics.

## 3. LinkedHashSet: uniqueness plus encounter order

Sometimes the order in which distinct elements first arrive matters. A reconciliation report may need to preserve gateway input order so an operator can compare the report with the original file. Sorting identifiers changes that order, while HashSet makes no ordering promise. LinkedHashSet solves this by combining hashing with a linked encounter-order structure. In OpenJDK, the backing map is a LinkedHashMap; its entries maintain links that permit ordered traversal independently of bucket placement.

```text
Input: B, A, B, C
Hash membership: {A, B, C}
Encounter chain: B <-> A <-> C
```

A normal add of an already present element does not move it to the end. This means first occurrence wins for encounter order. Java 21 introduces sequenced collection operations, and LinkedHashSet supports explicit addFirst and addLast to position elements, including repositioning existing elements. The distinction matters: normal add and explicit repositioning have different semantics. If an API needs a reverse encounter order, reversed provides a view rather than necessarily allocating a new independent collection.

The extra links cost memory, but iteration is proportional to the number of elements rather than the backing table capacity. This can be beneficial when an application frequently traverses a sparsely populated set. Do not choose LinkedHashSet merely because the printed output looks nicer. Choose it because encounter order is part of the requirement. If clients depend on a deterministic response, explicitly document whether that order is first occurrence, sorted value, or some business ranking. A deterministic order is not the same as a sorted order.

For a snapshot that preserves first-seen order, construct a new LinkedHashSet from the source and wrap it with Collections.unmodifiableSet. The copy prevents subsequent structural changes to the source from appearing in the snapshot, while the wrapper prevents changes through the returned reference. This remains a shallow copy. If the caller needs a sequenced API, use the appropriate sequenced wrapper in Java 21. If the source itself has unspecified iteration order, copying it into LinkedHashSet merely preserves that observed order, not the original arrival order that was already lost.

## 4. TreeSet: uniqueness plus sorted navigation

A different requirement arises when the service needs to find the next available settlement time after a requested time, or the largest eligible amount not exceeding a limit. A hash table can check exact membership efficiently, but it does not directly answer nearest-neighbor questions. Searching every element for a floor or ceiling costs linear time. A sorted structure maintains order so it can navigate to the desired region.

TreeSet implements NavigableSet and uses a TreeMap. The tree is a red-black tree in the standard TreeMap implementation. A binary search tree stores smaller elements on one side and larger elements on the other according to a comparison rule. If inserted values are already sorted, an ordinary unbalanced tree can degenerate into a chain. A red-black tree maintains balancing invariants using node colors, recoloring and rotations. A rotation changes parent-child relationships while preserving the in-order sequence. These mechanisms bound height logarithmically; they do not require every leaf to be at the same depth.

```text
             40
           /    \
         20      60
        /  \    /  \
      10   30  50   70
```

This is a conceptual balanced search tree, not a claim about exact OpenJDK node colors or shape. To find 50, compare with 40, move right to 60, then left to 50. To insert 55, follow comparisons until a missing child is found, then rebalance if required. In-order traversal visits the left subtree, node and right subtree, yielding ascending order. The documented cost for add, remove and contains is logarithmic in set size, assuming constant-time comparisons. A comparator that performs network calls or expensive transformations can dominate the tree cost.

NavigableSet provides four related operations. lower returns the greatest element strictly below the argument; floor includes equality. higher returns the least element strictly above the argument; ceiling includes equality. With values 10, 20, 40, 60, querying 20 yields lower=10, floor=20, ceiling=20, higher=40. Querying 25 yields lower=floor=20 and higher=ceiling=40. A missing neighbor returns null. first and last throw on an empty set, whereas pollFirst and pollLast remove and return an endpoint or null when empty. Avoid using a null-permitting comparator when null would make missing-neighbor results ambiguous.

<div data-study="set-navigation"></div>

A range such as subSet(20,true,60,false) includes 20 and 40 but excludes 60. It is a backed view, not an independent snapshot. Removing 40 from that view removes it from the original set. Attempting to add a value outside the view's bounds throws IllegalArgumentException. This is useful for operating on a range without copying, but it can surprise callers and expose internal state. Copy the range if it crosses an ownership boundary. A TreeSet constructed from a SortedSet preserves its comparator; if copying through a plain Collection reference, explicitly supply the comparator when needed.

## 5. Comparable and Comparator: where order comes from

Comparable is an interface implemented by a type to express its natural order. Its compareTo method returns a negative integer when the receiver precedes the argument, zero when they are equivalent for ordering, and a positive integer when it follows. The magnitude is irrelevant; callers must use the sign. Integer and String already implement natural order. A domain class may implement Comparable if there is a clear, stable default ordering that makes sense across callers.

Comparator is an external comparison strategy. It is useful when a type has several valid orderings or cannot be modified. A transaction might be sorted by amount for a report, timestamp for an audit trail, or ID for reconciliation. Making one of these the natural order can create confusion if no single order is canonical. External comparators allow the caller to state the intended policy explicitly.

```java
record Payment(String id, long cents) {}
Comparator<Payment> order =
    Comparator.comparingLong(Payment::cents)
              .thenComparing(Payment::id);
```

The first comparison orders amounts. Only when amounts are equal does the second compare IDs. This is lexicographic ordering over a tuple: compare the first component, then the next if necessary. comparingLong avoids boxing the extracted primitive amount. For descending amounts and ascending IDs, reverse the first comparator before chaining the second. Reversing the final combined comparator reverses both components, a frequent reporting defect.

Comparison contracts are more than style. The sign of compare(a,b) must oppose the sign of compare(b,a). If a precedes b and b precedes c, a must precede c; this is transitivity. If a and b compare as zero, they must compare with any third element using the same sign. These rules make navigation coherent. A comparator that changes based on the current clock, random values, mutable configuration or a database lookup can violate the rules even when each individual call seems plausible. Sorting may reject some inconsistent comparators, but absence of an exception does not prove correctness.

A common implementation mistake is subtracting integers: return a-b. For a=Integer.MAX_VALUE and b=-1, the mathematical difference is 2147483648, outside int range, so the Java result wraps negative. The comparator now says the larger value is smaller. Use Integer.compare or Long.compare, or comparator factories. Avoid converting a long difference to int; narrowing can lose information. Null handling must also be explicit: Comparator.nullsFirst and nullsLast define how null values are ordered when the domain permits them. Otherwise reject null at the boundary.

## 6. The TreeSet equality trap

The most important distinction today is that TreeSet uses comparison equivalence to determine whether a new element belongs to the set. If compare(a,b) returns zero, the tree considers the element already present. For the set to obey the general Set equality contract, this equivalence should agree with equals. A comparator that compares only payment amounts makes two different payment IDs with the same amount equivalent in the tree. Adding the second returns false, even though the records are unequal.

```text
P1, 500 cents -> insert
P2, 500 cents -> compare amount = 0 -> rejected
Fix: compare (amount, ID) -> nonzero -> both retained
```

<div data-study="set-tie"></div>

For the Payment record above, amount plus ID covers all equality components. If the record later gains currency or timestamp, reconsider the comparator; merely adding an ID tie-break does not universally guarantee consistency. The correct solution depends on identity semantics. If IDs alone define business identity, maintain a map keyed by ID and sort a separate list of values. A sorted List can preserve distinct elements even when their comparator returns zero; TreeSet cannot. This is why replacing a list sort with a TreeSet to obtain a sorted response can silently lose records.

BigDecimal is a classic interview example. new BigDecimal("1.0") and new BigDecimal("1.00") compare numerically as zero but equals distinguishes their scales. A HashSet keeps both, whereas a naturally ordered TreeSet retains one. Neither outcome is inherently a business decision: decide whether scale is meaningful. For currency, normalize to a documented scale with explicit rounding rules or represent fixed minor units, and include currency when needed. Do not silently normalize data when precision itself carries meaning.

Another defect arises when a field used for ordering changes while an element is in a tree. The tree's links reflect the previous ordering; a lookup using the new value may follow a different path. Use immutable elements, or remove the old element before changing its ordering fields and reinsert it. The same principle applied yesterday to hash keys. The tree does not continuously monitor object fields.

## 7. Set algebra and choosing the correct implementation

Union combines elements from either input. Intersection retains elements present in both. Difference retains elements in the first but not the second. Java exposes these through addAll, retainAll and removeAll. They mutate the receiving collection, so copy first if the inputs are owned by another component. For gateway IDs A,B,C and ledger IDs B,C,D, union is A,B,C,D; intersection B,C; gateway-only A; ledger-only D. This is the basis of today's reconciliation lab.

The cost depends on both collections. Intersecting a hash set with a list may perform a linear membership search for each element. Converting the lookup side to a hash set can reduce expected work to linear in the combined sizes, at the expense of extra memory. If both sides are already sorted, a two-pointer merge can produce an intersection in linear time with little auxiliary memory. For a dense bounded integer domain, a BitSet may be more compact than boxed Integer objects. These are workload choices, not universal rules.

| Requirement | Starting choice |
|---|---|
| Unordered membership | HashSet |
| First-seen order | LinkedHashSet |
| Sorted neighbors and ranges | TreeSet |
| Preserve all equal-ranked records | List plus sort |
| Immutable membership snapshot | Set.copyOf |
| Concurrent membership | ConcurrentHashMap.newKeySet |
| Concurrent sorted navigation | ConcurrentSkipListSet |

Concurrent collections have their own iteration and atomicity contracts. Wrapping a set with Collections.synchronizedSet does not automatically make a sequence of operations atomic; external synchronization may be required. ConcurrentHashMap.newKeySet supports atomic membership insertion within one process but not distributed uniqueness. Choose based on correctness first, then measure throughput and memory. In a latency-sensitive service, avoid repeated sorting when a maintained sorted index is actually required, but remember that maintaining such an index adds work on every write.

## 8. Production diagnosis and verification

Imagine a report originally sorted a list by amount. A refactor replaces the list with a TreeSet to avoid a separate sorting step. The report now contains fewer payments than the database query. There is no exception. The likely cause is comparison equivalence collapsing distinct records. Reproduce with two equal-amount records, inspect the comparator, check the boolean result of add, and compare counts at each pipeline stage. Restore a sorted list if duplicates by rank are valid, or use a complete stable ordering consistent with equality. Add regression tests for ties, extreme numeric values and mutable-field attempts. Avoid logging real payment payloads; synthetic identifiers and aggregate counts are sufficient.

For comparator testing, check sign symmetry and transitivity across triples, plus consistency with equals when used for a Set. Test minimum and maximum integers, equal amounts with distinct IDs, null policy and reversed ordering. A property-based test generates many values and checks these invariants rather than relying on a few examples. For performance, use JMH with realistic cardinality, key distribution and read/write ratio; do not infer production latency from one wall-clock loop. Profile allocation and retained memory separately from CPU. These habits turn a collection interview question into an engineering discussion about contracts, invariants and operational evidence.

## Hands-on lab (45 minutes)

Compile and run the wallet reconciliation example.

```bash
javac --release 21 SetPlayground.java
java -ea SetPlayground
```

Expected output: first seen [B, A, C]; common [B, C]; gateway only [A]; ranked payments 2; all checks passed. The assertions demonstrate collision safety, equal-amount loss with a bad comparator, range-view mutation and both DSA solutions. The lab is local and single-threaded.

Exercises: (1) report ledger-only IDs without mutating inputs; (2) rank by descending amount then ascending ID; (3) return an independent range snapshot; (4) demonstrate BigDecimal equality differences; (5) replace subtraction comparator and test extremes. [Solutions](solutions.md).

## DSA (55 minutes)

### Intersection of Two Arrays — 25 minutes
Given two integer arrays, return unique values present in both. Brute force compares each pair, O(nm), with a result set for uniqueness. Build a hash set from the smaller array, scan the larger and remove a matching value after recording it. Each value is emitted once. Expected O(n+m) time and O(min(n,m)) auxiliary storage excluding output. Example [4,9,5] and [9,4,9,8,4] returns 9 and 4 in scan order; any order is acceptable. Empty arrays and duplicates are essential tests. Sorting both and merging is an alternative if hashing is undesirable. [Problem](https://leetcode.com/problems/intersection-of-two-arrays/).

### Merge Intervals — 30 minutes
Given closed intervals, merge overlapping ranges. A brute-force approach repeatedly finds and merges overlapping pairs until none remain; naive repeated scanning can be cubic. Sort by start, then maintain the last merged interval. If next.start <= last.end, extend end to max; otherwise append a new interval. The invariant is that the output prefix is sorted and disjoint, and the last interval contains every overlapping interval processed so far. Sorting ensures no later interval can overlap an earlier finalized interval without also crossing the current one. O(n log n) time, O(n) output and copy storage in our non-mutating implementation. Example [1,3],[2,6],[8,10],[10,12] becomes [1,6],[8,12]. Touching closed intervals merge; half-open intervals need a different boundary policy. Test empty, nested, touching and extreme endpoints. [Problem](https://leetcode.com/problems/merge-intervals/).

## Interview revision (25 minutes)

<details><summary>Why can HashSet retain two equal-hash elements?</summary>Hashing selects candidates; equals distinguishes elements.</details>
<details><summary>Why can TreeSet lose unequal records?</summary>Comparison zero defines tree membership equivalence.</details>
<details><summary>Why not use subtraction to compare?</summary>Overflow can reverse the comparison sign.</details>
<details><summary>When prefer LinkedHashSet?</summary>When first-seen encounter order is required without duplicates.</details>
<details><summary>How would you diagnose missing report rows?</summary>Check counts and add return values, reproduce ties, inspect comparator and restore the intended identity model.</details>

Behavioral practice: describe a synthetic report regression using situation, task, action and result. Explain what evidence you would collect, how you would test the fix and how you would prevent recurrence. Do not invent a past incident.

## Assessment

<div data-study="quiz" data-lesson="day08"></div>

1. What defines duplicates in HashSet? (Hash alone / equals with consistent hashCode / Insertion index)
2. What order does LinkedHashSet preserve by default? (Insertion / Numeric / Hash)
3. TreeSet comparator returns zero for unequal records. What happens? (Both retained / Second rejected / Always exception)
4. Which operation finds the least element strictly above x? (ceiling / floor / higher)
5. Why avoid subtraction in a comparator? (Overflow / Allocation always / It cannot compile)
6. What does retainAll do? (Union / Intersection in place / Sort)
7. Does a TreeSet range view copy elements? (Yes / No)
8. What is the usual TreeSet contains complexity? (O(log n) comparisons / O(1) guaranteed / O(n²))
9. Can an in-memory set guarantee distributed idempotency? (Yes / No)
10. Which comparator expression reverses only amount before ID tie-break? (comparingLong(...).reversed().thenComparing(...) / comparingLong(...).thenComparing(...).reversed())

[Explained answers](solutions.md).

## Checklist

<div data-study="checklist" data-lesson="day08"></div>

- [ ] Explain set equality and hash routing
- [ ] Trace tree insertion and navigation
- [ ] Compare insertion order and sorted order
- [ ] Fix comparator overflow and missing tie-break
- [ ] Run wallet example with assertions
- [ ] Solve Intersection of Two Arrays
- [ ] Solve Merge Intervals
- [ ] Review assessment and production scenario

## References

- [Java 21 Set](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Set.html)
- [HashSet](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashSet.html)
- [LinkedHashSet](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/LinkedHashSet.html)
- [TreeSet](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TreeSet.html)
- [Comparator](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html)
- [Comparable](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Comparable.html)
