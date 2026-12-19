# Day 5 — Exercises and solutions

1. Replace ordinary addition with Math.addExact. Why? Ordinary long arithmetic wraps on overflow; exact addition throws before assignment.
2. Retry a declined debit after crediting the wallet. The stored decline is returned; a new logical payment needs a new key.
3. Explain concurrent debit failure. Both threads can observe sufficient funds before either changes the balance. Protect the entire check-and-update operation; distributed persistence needs coordinated transactions.
4. Explain unbounded history retention. The map keeps entries reachable. Define durable retention and expiry semantics.
5. DSA: test subarray sums with zeros, negative values and an empty array. Seed the empty prefix and query before insertion to avoid counting empty subarrays.
6. Product except self: test one zero, two zeros and negative numbers. The two-pass algorithm needs no division; respect integer range constraints.

The wallet is single-threaded and not crash-safe. Never use it for real payments.
