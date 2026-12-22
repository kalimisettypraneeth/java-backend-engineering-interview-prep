# Day 7 solutions

1. Currency counts: Map<String,Integer> counts = new HashMap<>(); counts.merge("USD",1,Integer::sum); repeat for each payment. Use long counts if volume warrants it.
2. Map<String,String> m=new HashMap<>(); m.put("present",null); both m.get("present") and m.get("absent") return null, but containsKey distinguishes them.
3. Hashes 1,17,33 all select bucket 1 at capacity 16. At 32, 1 and 33 stay in 1; 17 moves to 17.
4. Durable idempotency: define a unique composite key (wallet, request ID) in a shared database; atomically insert the request and apply the payment within the appropriate transaction. Compare canonical payload on replay and reject conflicts. Handle retry after ambiguous commit by reading durable status. Local map is not sufficient.

## DSA
The runnable source contains both algorithms. Prefix frequency invariant: before processing a prefix, the map counts all earlier prefixes including the initial zero. Query p-k before merging p. Longest consecutive invariant: only minimal elements of runs start scans; duplicates are eliminated by the set. Guard integer boundaries. Both expected O(n) time, O(n) auxiliary space.

## Quiz answers
1. **Equal hash codes** — Equal objects must have equal hash codes.
2. **1** — 33 & 15 = 1.
3. **12** — 16 × 0.75 = 12.
4. **No** — Distinct keys can share hashes or buckets.
5. **Moves to 17** — The old capacity bit is set.
6. **null in both cases** — Use containsKey to distinguish.
7. **No** — Use synchronization or an appropriate concurrent design.
8. **LinkedHashMap** — LinkedHashMap maintains encounter order.
9. **No** — Equal-hash non-comparable keys can require broader search.
10. **Stored hash may no longer match lookup hash** — Key equality and hash must stay stable while stored.
