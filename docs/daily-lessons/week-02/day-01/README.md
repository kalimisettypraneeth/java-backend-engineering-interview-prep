# Day 6 — Java Collections, ArrayList and LinkedList

Monday December 21, 2026. Week 2. Java 21. Assigned, not learner-confirmed complete.

## Core reading (55 minutes)

Arrays have fixed length; collections abstract storage and operations. Iterable enables traversal, Collection defines common operations, List preserves positions, Set enforces uniqueness, Queue models pending work, Deque supports both ends. Map associates keys and values and is not a Collection. Declare List<String> rather than ArrayList<String> when callers need only the interface, but remember implementation costs differ.

### ArrayList
A resizable array stores references, not necessarily contiguous objects. Size counts elements; capacity counts slots. Appending checks capacity, stores the reference and increments size. If full, allocate a larger array and copy references. Geometric growth gives amortized O(1) append: with illustrative doubling, copying 1+2+4+8+16 slots costs 31 across the sequence. Individual expansion is O(n); exact growth is not an API guarantee. Preallocation reduces copying but does not create elements. Validate capacity estimates to avoid memory exhaustion.

    index: 0 1 2 3 4 5
    slots: A B C - - -
    size = 3; capacity = 6

Insertion at index 1 shifts B and C right; removal shifts the suffix left. Indexed reads are O(1); search and middle insertion O(n). Removing the last element is O(1).

### LinkedList
Java uses doubly linked nodes, each holding element, previous and next references. First and last pointers provide endpoint access.

    null <- [A] <-> [B] <-> [C] -> null

Insertion at a known iterator position rewires neighboring references in constant time. Indexed insertion first locates the node, generally O(n). Java traverses from the nearer endpoint. Repeated get(i) in a loop therefore costs O(n²), whereas iterator traversal costs O(n). ArrayList indexed traversal costs O(n). Both search by value in O(n).

ArrayList often wins in practice because contiguous reference slots favor cache locality and avoid per-node allocations. Linked nodes can cause dependent memory loads and more garbage collection. Benchmark representative workloads; asymptotic complexity does not predict exact latency. Prefer ArrayDeque for ordinary single-threaded FIFO and endpoint operations; consider LinkedList for repeated edits at a known iterator position.

| Operation | ArrayList | LinkedList |
|---|---|---|
| Indexed read | O(1) | O(n) |
| Append | Amortized O(1) | O(1) |
| Prepend | O(n) | O(1) |
| Indexed middle insert | O(n) | O(n) |
| Remove last | O(1) | O(1) |
| Iterator traversal | O(n) | O(n) |

### Ownership, views and snapshots
A private final list field prevents reassignment, not mutation. Returning the field exposes internal state: callers can clear transaction history. List.copyOf returns an unmodifiable snapshot of references and rejects null elements. It is shallow: mutable elements remain shared. Collections.unmodifiableList returns a live view; Arrays.asList returns a fixed-size array-backed list supporting replacement; new ArrayList<>(source) creates a mutable shallow copy; List.of is unmodifiable and rejects null.

    source [A,B] -> view [A,B]
                 -> snapshot [A,B]
    source [X,B,C] -> view [X,B,C]
                   -> snapshot [A,B]

subList is a backed range view. Setting a view element updates the original. Structural changes outside the view invalidate its defined behavior; a small view can retain a large backing collection. Copy ranges for independent API pages.

### Iteration
Enhanced for uses an iterator. Direct structural removal during traversal may trigger ConcurrentModificationException even in one thread. Use Iterator.remove after next, or removeIf. Fail-fast is best-effort diagnostics, not synchronization. Java 21 sequenced collections expose getFirst, getLast and reversed; reversed is a view, not an independent copy. Integer lists overload remove(int index) and remove(Object value): use Integer.valueOf to remove by value.

### Production scenario
A refactor replaces ArrayList with LinkedList while retaining repeated get(i). CPU and latency rise for 100,000 transactions. Inspect actual collection type, CPU profile, allocation rate and input size; replace indexed traversal with enhanced for; compare throughput and latency. Avoid exposing mutable history and validate pagination bounds. These examples are single-threaded and do not guarantee durability.

## Hands-on (45 minutes)
[CollectionsPlayground.java](CollectionsPlayground.java) implements a wallet history, immutable transaction records, defensive snapshots, overflow-safe pagination and assertions.

    javac --release 21 CollectionsPlayground.java
    java -ea CollectionsPlayground

Expected: snapshot size 3, current size 4, total cents 5500, all checks passed.

Exercises: expose and then fix the internal list; explain long pagination arithmetic; remove TEMP IDs safely; predict remove(1) on [10,20,30]. [Explained solutions](solutions.md).

## DSA (55 minutes)
Reverse Linked List (25 min): store nodes in an array and reconnect in reverse, O(n) time/space; optimize with previous/current/next references, O(n) time and O(1) space. Save next before overwriting current.next. Invariant: previous is reversed prefix, current first unprocessed node. Test empty, singleton and longer lists. [LeetCode 206](https://leetcode.com/problems/reverse-linked-list/).

Linked List Cycle (30 min): store visited node identities in a set, O(n) time/space; optimize with Floyd slow/fast pointers, O(n) time and O(1) space. Fast advances twice, slow once; compare identity after advancing. Guard fast and fast.next. Test empty, self-cycle, repeated values without cycle and tail cycle. [LeetCode 141](https://leetcode.com/problems/linked-list-cycle/). Code in solutions.

## Interview revision (25 minutes)
<details><summary>Why amortized append?</summary>Occasional copying costs are distributed across many cheap appends; individual latency can spike.</details>
<details><summary>Is LinkedList insertion always constant?</summary>No, indexed location requires traversal.</details>
<details><summary>Why prefer ArrayList?</summary>Indexed access, locality and lower node allocation overhead.</details>
<details><summary>Does copyOf deeply freeze elements?</summary>No, it shares element references.</details>
<details><summary>Does fail-fast imply thread safety?</summary>No, it is diagnostic only.</details>

Quiz and checklist: [Academy metadata](academy.json); answers also in solutions.

- [ ] Explain size/capacity and amortization
- [ ] Compare list implementations and traversal
- [ ] Explain views, snapshots and iterator rules
- [ ] Run wallet assertions
- [ ] Solve both DSA problems
- [ ] Review quiz mistakes

## References
- [Java 21 ArrayList](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayList.html)
- [Java 21 LinkedList](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/LinkedList.html)
- [Java 21 List](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html)
- [Java 21 RandomAccess](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/RandomAccess.html)
