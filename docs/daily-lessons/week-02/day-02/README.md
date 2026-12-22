---
title: 'Day 7 — HashMap internals and hashing'
---

# Day 7 of 80 — HashMap internals and hashing

Tuesday, December 22, 2026 | Week 2 | Java 21 | 180 minutes. Assigned, not learner-confirmed complete.

| Activity | Minutes |
|---|---:|
| Core reading | 55 |
| Wallet index implementation | 45 |
| DSA: prefix sums and hash sets | 55 |
| Interview revision | 25 |

[Java source](HashMapPlayground.java) · [Explained solutions](solutions.md)

## 1. From searching a list to indexing a map

Yesterday we stored transactions in a List. Imagine a service that receives a transaction identifier and must find the corresponding payment. With an unsorted list, it examines entries one by one. If the identifier is absent, it must examine the entire list. For a million entries that can mean a million comparisons for one request. An index changes the problem: instead of asking where in a sequence an object appears, we ask which value is associated with a key.

A Map<K,V> is an abstraction for associations. K denotes the key type and V the value type. A map contains at most one mapping per equal key, but many keys can have equal values. A payment identifier can map to a payment record, a currency code to an exchange rate, or an account identifier to a balance. A second put with an equal key replaces the associated value rather than creating another mapping. The return value of put is the previous value, or null when there was none (which is ambiguous if null values are permitted).

A hash table is one way to implement that abstraction. An array provides fast indexed access, but a transaction identifier is not a convenient small integer index. A hash function transforms a key into an integer, and the implementation converts that integer into a valid array position. We call each position a bucket or bin. Several keys can map to one bucket, so the table must also resolve collisions. This separation between logical key and physical location is the central idea.

Consider a toy system with eight buckets and keys represented by integers. The key 13 maps to bucket 5 because 13 modulo 8 is 5. Key 21 also maps to bucket 5. We cannot simply overwrite the first value: the keys differ. Instead, the bucket holds multiple entries and a lookup checks which entry actually matches the requested key. Hashing narrows the search; equality establishes identity in the logical domain.

HashMap is the general-purpose hash table implementation in Java. It is not a database, a durable cache or a concurrency primitive. The Map interface does not require a hash table at all: TreeMap uses ordering, and other implementations have different semantics. Choose an implementation based on requirements rather than the convenience of its constructor.

## 2. Equality and the hash contract

Java's Object defines equals and hashCode. Equality must be reflexive, symmetric, transitive and consistent while the relevant state is unchanged, and a non-null object must not equal null. If two objects are equal, their hash codes must match. The converse is false: there are only 2^32 possible int hash codes but vastly more possible objects. Collisions are inevitable.

For example, the strings Aa and BB have the same Java String hash code, 2112. Their characters differ, so equals returns false. A correct map stores both. Conversely, two independently constructed records representing the same wallet and transaction identifier should compare equal and find the same mapping. A record generates component-based equality and hashing unless overridden. A record is not deeply immutable: a mutable component can still change its equality behavior. Prefer stable components such as String and primitive values for keys.

A common bug is overriding equals but inheriting Object.hashCode. Two logically equal instances may then have different hashes and the map can fail to find an existing entry. Another bug is implementing hashCode as a constant. This is legal if equality is otherwise correct, but it destroys distribution. Correctness and performance are separate obligations. A useful hash incorporates the fields that define equality and distributes typical inputs across the integer range. It need not be cryptographically secure; hashCode is not a password hash, signature or unique identifier.

Imagine a composite key consisting of wallet ID and transaction ID. If transaction IDs are unique only within a wallet, using transaction ID alone would merge unrelated payments. Equality must express the business identity, not merely a convenient subset of fields. This is a domain modeling issue before it is a collection issue. Normalize identifiers only if the business contract requires normalization; indiscriminately lowercasing case-sensitive IDs can create false matches.

## 3. Inside the table: spreading and indexing

The following implementation discussion refers to OpenJDK 21, not a guarantee for all Map implementations or future JDK versions. The table is an array of node references. A typical node retains a computed hash, key reference, value reference and a link to another node in its bin. The backing array is normally allocated lazily. The capacity is a power of two, allowing a bit mask to select the bucket.

For a non-null key, OpenJDK mixes the original hash with its upper 16 bits using XOR and an unsigned right shift. A null key uses zero. The bucket index is the mixed hash AND (capacity minus one). With capacity 16, the mask is binary 1111, so only four low bits select the index. Spreading helps when the original hash varies primarily in higher bits. It is not a cryptographic operation and cannot repair every poor hash function.

Consider raw hash 17 (binary 10001). Its upper 16 bits are zero, so the spread value remains 17. With capacity 16, 17 AND 15 equals 1. With capacity 32, 17 AND 31 equals 17. A negative hash is also valid: masking yields a nonnegative index within the table. Using Math.abs(hash) is not a robust substitute because Integer.MIN_VALUE cannot be represented as a positive int.

```text
key -> hashCode -> spread -> mask -> bucket
                                      |
                                      v
table[1] -> [hash=1,key=A,value=...] -> [hash=17,key=B,value=...]
table[2] -> empty
```

The array is a directory; each node is a stored mapping. A collision can mean identical full hashes or merely identical bucket indexes. The latter may disappear when capacity increases. The former persists regardless of the capacity if the spread hashes remain identical.

<div data-study="hash-buckets"></div>

## 4. How put and get work

A put operation first computes the key's hash and selects a bucket, allocating the table if necessary. If the bucket is empty, it installs a new node. Otherwise it examines the existing bin. It checks the stored hash and then reference identity or logical equality. A matching key causes value replacement. If no matching key exists, a new mapping is added. Depending on bin shape, insertion may involve linked nodes or a tree. The size increases only for a new mapping, not for replacement.

A get follows the same routing process. It computes the current key hash, selects the bucket, and examines candidate entries. The hash comparison is a useful early rejection; equals distinguishes colliding keys. If a match exists, get returns the associated value. Otherwise it returns null. HashMap permits a null key and null values, so get alone cannot distinguish a missing mapping from a mapping explicitly associated with null. containsKey answers that distinction. getOrDefault returns the default only when the key is absent, not when the key is present with a null value.

Walk through put(A, 100), put(B, 200), put(A, 150) when A and B share a bin but are unequal. The first call creates a node. The second searches that bin and adds another node. The third locates A and changes its value to 150. Size remains two. A subsequent get(B) finds 200. This is why hash collisions are not data loss in a correctly implemented table.

The key reference stored in a node need not be replaced when an equal key is used for a subsequent put. Do not depend on replacement of the original key object. The logical mapping is the contract. If the value is mutable, retrieving it exposes that mutable object unless the surrounding API makes a defensive copy or uses immutable values.

Map views such as keySet, values and entrySet are backed by the map. Removing through supported view operations can remove mappings. Iterating entrySet avoids a separate lookup for each key when both key and value are required. A snapshot such as Map.copyOf is unmodifiable and rejects null keys and values, but shares references to contained objects. Recall yesterday's distinction between views and snapshots.

## 5. Capacity, load factor and resizing

Size is the number of mappings. Capacity is the number of buckets. Load factor describes how densely the table is allowed to fill before ordinary growth. The default settings are capacity 16 and load factor 0.75. At that capacity, the usual threshold is 12 mappings. Inserting the thirteenth distinct key triggers growth under ordinary conditions; replacing an existing key does not. Collision-driven growth can occur independently.

Why not use an enormous table? Empty buckets consume memory and scanning them costs time. Why not use a tiny table? More keys share bins, increasing comparisons and pointer traversal. The default is a compromise. For an expected number of mappings, Java 21 provides HashMap.newHashMap(expectedMappings), which expresses the intended count rather than a raw initial bucket capacity. For example, newHashMap(1000) plans for about 1000 mappings at the default load factor. Avoid treating the exact internal capacity as a public API promise.

When a table doubles, one additional bit becomes part of the index mask. Every entry from an old bin either stays at its old index or moves to that index plus the old capacity. Consider capacity 16, old bin 1, spread hashes 1, 17 and 33. After doubling to 32, hashes 1 and 33 stay in bin 1; hash 17 moves to bin 17. The old-capacity bit decides which group receives each entry. OpenJDK can redistribute using the stored hash instead of invoking user hashCode again.

```text
old capacity 16: bin 1 -> hash 1 -> hash 17 -> hash 33
new capacity 32: bin 1 -> hash 1 -> hash 33
                 bin 17 -> hash 17
```

Growth requires a larger array and work proportional to the table and its entries. Individual insertions can therefore be expensive. Across a long sequence with geometric growth, the resizing cost is amortized. With well-distributed keys and bounded-cost equality and hashing, basic lookup and insertion are expected constant time. This is not a hard latency guarantee. A service handling large batches may experience allocation spikes, garbage collection or slow requests around resize boundaries. Pre-size from a trusted estimate, measure the workload, and avoid unbounded maps.

Iteration over HashMap depends on capacity as well as size. Removing entries does not generally shrink its backing table automatically. A map that once held a million entries may remain expensive to scan after most are removed. If retention is a problem, consider rebuilding a smaller map under controlled ownership, rather than assuming clear or remove releases all backing storage.

<div data-study="hash-resize"></div>

## 6. Collision chains and tree bins

A short collision chain is inexpensive. A long chain requires examining many entries, which can make lookup linear in the number of entries in the bin. OpenJDK uses balanced tree bins to improve many heavily colliding cases. A red-black tree is a binary search tree with color and balancing constraints that limit its height. Rotations and recoloring maintain these constraints during insertion and removal.

The OpenJDK 21 implementation uses a treeification threshold constant of 8, a minimum table capacity of 64, and a split-bin untreeification threshold of 6. These are implementation details. In the ordinary put path, appending to a list bin already containing eight nodes can trigger conversion; at smaller table capacities the implementation tries resizing instead. Do not memorize the misleading rule that every eighth insertion always produces a tree. Different update paths and resize/removal conditions matter.

Tree ordering first uses hashes and can use compatible Comparable keys to resolve equal hashes. A balanced tree has logarithmic height, but that does not guarantee logarithmic lookup for every possible key type: equal-hash keys without a useful comparable ordering can require searching more than one branch. The accurate interview answer is expected O(1) under good dispersion, potentially linear for pathological cases, with tree bins improving many collision-heavy workloads. The public Map contract does not guarantee a particular tree threshold or representation.

Tree nodes require additional references and bookkeeping. Converting every bin to a tree would waste memory and CPU for typical short chains. Adaptive representation is an engineering trade-off: optimize the common case while mitigating some worst cases. A hash-flooding workload can still consume CPU and memory; bound request size, key counts and cache retention. Do not treat treeification as a complete denial-of-service defense.

## 7. Mutable keys and lost mappings

Suppose a key has an integer id, and both equals and hashCode depend on that id. Insert the key when id is 1. The table stores the hash computed at insertion. Now mutate id to 2. A lookup computes a new hash and may select a different bucket. Even if it selects the same bucket, the stored hash can differ. The original node remains in the map, but ordinary lookup may fail. The map has not necessarily lost the object; the application's key contract is broken.

The demonstration in HashMapPlayground deliberately mutates a key, checks that lookup fails in the tested implementation, then restores the original id and finds the mapping again. This is a diagnostic example, not a repair strategy. The Map contract does not define behavior when a key is changed in a way that affects equality while it is stored. Remove before mutation and reinsert only when ownership is clear; better, use immutable keys.

A final reference does not make the referenced object immutable. A record containing a mutable List can still be a problematic key. Use immutable components or defensive copies of the equality-relevant data. Avoid using entities whose database-generated identifier changes after insertion into a set or map. A production symptom may be an apparently missing cache entry, duplicate logical keys, unexpected memory growth or inconsistent deduplication.

## 8. Choosing the right map and update operation

HashMap is appropriate for local unordered lookup. LinkedHashMap adds predictable encounter order, normally insertion order, and can support access order for an LRU-like policy. TreeMap maintains sorted keys and supports range queries with logarithmic basic operations. Its comparator must be compatible with the intended equality semantics; a comparator returning zero for distinct domain keys treats them as one key in that map. ConcurrentHashMap supports concurrent access and rejects null keys and values. Its per-key atomic operations do not automatically make a multi-key business transaction atomic.

| Need | Starting choice |
|---|---|
| Unordered local index | HashMap |
| Predictable insertion order | LinkedHashMap |
| Sorted/range queries | TreeMap |
| Shared concurrent index | ConcurrentHashMap |
| Read-only snapshot | Map.copyOf |

Use putIfAbsent for inserting only when no non-null mapping exists; a null mapping is treated as absent for this operation. computeIfAbsent is useful for grouping, for example groups.computeIfAbsent(currency, k -> new ArrayList<>()).add(payment). A null result from the mapping function does not establish a new mapping. merge is convenient for counting: counts.merge(currency, 1, Integer::sum). A null remapping result removes the mapping. Avoid modifying the same map inside its computation callbacks; keep callbacks short and side-effect controlled.

None of these methods makes an ordinary HashMap thread-safe. A check-then-act sequence such as containsKey followed by put can race. ConcurrentHashMap offers stronger guarantees for individual operations, but a distributed payment service needs durable idempotency, typically a database uniqueness constraint and transaction boundaries. An in-memory map disappears on restart and is not shared between service instances. The wallet index today is a single-threaded teaching model, not a production payment ledger.

## 9. Performance and debugging in production

When a lookup becomes slow, first identify whether the time is in hashing, equality, allocation, resizing or application work surrounding the map. A complex key that recomputes a hash over a large array can make each operation expensive even when the bin contains one entry. An equals method that queries a database would be an especially poor key design. Key comparison should be predictable and free of external side effects.

Measure with representative key distributions and sizes. A microbenchmark should warm up the JVM, separate setup from measured operations and avoid dead-code elimination; JMH is a suitable tool. Do not compare a pre-sized map with a growing map without acknowledging the difference. Inspect CPU profiles for hashCode, equals and map internals; allocation profiles for nodes and arrays; heap dumps for retained keys and values. A high hit rate does not prove a cache is healthy if retention is unbounded.

For a duplicate-payment incident, establish the actual business key, inspect whether equality fields are stable, reproduce with independently constructed equal keys, and test conflicting payloads under the same identifier. Distinguish a local data structure bug from cross-instance races and missing durable constraints. Avoid logging full payment payloads or sensitive identifiers in production; use appropriately redacted diagnostics.

The senior-level takeaway is to reason across three layers: the Map contract, the particular implementation, and the business invariants. A correct hash function cannot compensate for a wrong domain key, and a correct local map cannot provide distributed exactly-once processing.

## Hands-on (45 minutes)

Implement the wallet index in [HashMapPlayground.java](HashMapPlayground.java). Compile and run with assertions enabled:

```bash
javac --release 21 HashMapPlayground.java
java -ea HashMapPlayground
```

Expected output:
```text
Registered payments: 1
Collision keys: 2
Hash 17: bucket 1 -> 17
All checks passed
```

Trace registration of an identical replay versus a conflicting amount. Then reproduce the mutable-key defect and explain why restoring the id works in this experiment. Exercises: add a currency count using merge; distinguish null from absence; compute bucket indexes for hashes 1,17,33 before and after resize; design a durable idempotency boundary. See [solutions](solutions.md).

## DSA (55 minutes)

### Subarray Sum Equals K — 30 minutes

Given an integer array and target k, count contiguous subarrays whose sum is k. Brute force starts at every index and extends a running sum, O(n²) time and O(1) extra space. The optimized approach uses prefix sums: if current prefix is p, every earlier prefix p-k identifies one valid subarray. Store frequencies rather than a set because multiple earlier prefixes can be equal. Seed zero with frequency one to count subarrays starting at index zero. Query before inserting the current prefix to avoid counting an empty subarray. For [1,1,1], k=2, prefixes 1,2,3 produce counts 0,1,1, total 2. Negative values invalidate a simple positive-only sliding window. Expected O(n) time and O(n) space. Use long for prefix and count; the example assumes the target and subtraction fit long (ordinary int-target problem constraints do). Test empty arrays, zeros and negative values. [Problem](https://leetcode.com/problems/subarray-sum-equals-k/).

### Longest Consecutive Sequence — 25 minutes

Find the longest run of consecutive integer values in an unsorted array. Sorting and scanning takes O(n log n) time; handle duplicates without breaking a run. A HashSet allows expected O(n) time and O(n) space: start a run only when its predecessor is absent, then advance while successors exist. Each distinct value belongs to one run and is visited at most once during run expansion. For [100,4,200,1,3,2,2], start at 1 and extend through 4; answer 4. Guard Integer.MIN_VALUE and MAX_VALUE to prevent wraparound from creating false adjacency. Test empty, duplicates and extreme values. [Problem](https://leetcode.com/problems/longest-consecutive-sequence/). Both implementations are in the Java source.

## Interview revision (25 minutes)

<details><summary>Why do equal keys need equal hashes?</summary>Hash routing must lead equal keys to the same candidate bin; equality then identifies the mapping.</details>
<details><summary>Why is HashMap not always O(1)?</summary>Hashing and equality have costs, collisions increase search work, and resize makes individual insertion expensive.</details>
<details><summary>Why a power-of-two capacity?</summary>Masking selects a valid bucket and doubling exposes one additional index bit, simplifying redistribution.</details>
<details><summary>Does a tree bin guarantee O(log n)?</summary>No, equal-hash non-comparable keys can require broader search.</details>
<details><summary>Why not use HashMap for distributed deduplication?</summary>It is local, volatile and unsynchronized; durable cross-instance uniqueness needs a shared transactional boundary.</details>
<details><summary>How would you debug a missing key?</summary>Check domain identity, equality/hash consistency, mutation after insertion, concurrency and null ambiguity; reproduce with synthetic keys.</details>

## Knowledge assessment

<div data-study="quiz" data-lesson="day07"></div>

Markdown fallback: 1. Equal keys must have what? (Equal hash codes / Same identity / Different hashes)
2. Capacity 16, spread hash 33: index? (0 / 1 / 15)
3. Default threshold at capacity 16? (8 / 12 / 16)
4. Does collision imply equality? (Yes / No)
5. What happens to old index 1 with hash 17 when capacity doubles from 16? (Stays 1 / Moves to 17 / Moves to 2)
6. What does get return for absent key or null mapping? (Always exception / null in both cases / Different sentinel)
7. Is HashMap safe for concurrent writes? (Yes / No)
8. Which map preserves insertion order by default? (HashMap / TreeMap / LinkedHashMap)
9. Does treeification guarantee logarithmic lookup for every key type? (Yes / No)
10. Why avoid mutable keys? (Stored hash may no longer match lookup hash / They cannot compile / They always cause resize)

[Explained answers](solutions.md).

## Checklist

<div data-study="checklist" data-lesson="day07"></div>

- [ ] Trace hash spreading and bucket selection
- [ ] Explain equality and collisions
- [ ] Trace resizing and treeification
- [ ] Reproduce mutable-key failure
- [ ] Run wallet index assertions
- [ ] Solve Subarray Sum Equals K
- [ ] Solve Longest Consecutive Sequence
- [ ] Review quiz and interview answers

## References

- [Java 21 HashMap API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html)
- [OpenJDK 21 implementation](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/HashMap.java)
- [Map API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Map.html)
- [Object API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html)
