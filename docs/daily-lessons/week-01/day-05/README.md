---
title: 'Day 5 — Core Java Assessment and Backend Engineering Practice'
---
# Day 5 of 80 — Core Java Assessment

Friday, December 18, 2026 | Java 21 | 180 minutes

55 minutes reading, 45 minutes coding, 55 minutes DSA, 25 minutes interview revision. Assigned, not learner-confirmed complete.

## Core reading

### Execution and bytecode
Java source is compiled into class files containing bytecode and metadata. The JVM loads, verifies and executes classes. HotSpot may interpret instructions and compile hot methods into native code; the specification does not mandate this optimization strategy. For a static integer addition method, iload_0 and iload_1 push local values onto the operand stack, iadd consumes them and pushes the sum, and ireturn returns it. Inspect javap -c -v to connect source to instructions. Optimized machine code need not preserve this literal sequence.

### References and identity
Java always passes values. For objects the copied value is a reference. Mutating a shared object is observable by the caller, but reassigning the parameter is not. A final reference prevents reassignment, not mutation. Records are shallowly immutable; mutable components require defensive copying. Stable immutable identifiers are useful for map keys.

### Encapsulation and invariants
A wallet should expose credit and debit operations instead of an unrestricted balance setter. An invariant is a condition that must remain true in valid states: nonnegative balance, positive amounts, stable identifiers and no silent overflow. Validate before mutation. Encapsulation alone does not make concurrent operations atomic. Composition allows a wallet to delegate fee calculation to a FeePolicy interface instead of creating a subclass for every fee strategy.

### Equality and hashing
Reference equality compares identity; equals compares logical equality according to the object's contract. Equal objects must have equal hash codes, but collisions are allowed. A hash table narrows lookup using a hash and then checks equality. Mutating equality-relevant fields after insertion may make a key unreachable by ordinary lookup. String equality is not a cryptographic constant-time comparison guarantee; use appropriate security APIs and never log secrets.

### Monetary arithmetic
Binary floating point cannot exactly represent many decimal fractions. 0.1 + 0.2 yields 0.30000000000000004. Integer minor units avoid that representation issue for fixed-scale currencies; not every currency has two decimal places. Math.addExact detects overflow. BigDecimal constructed from a decimal string preserves the intended decimal value; division may require explicit rounding. BigDecimal.equals considers scale, whereas compareTo compares numeric value.

### Failure and atomicity
Exceptions change control flow, not previously mutated state. A debit followed by a failed credit can leave an inconsistent transfer. Compute and validate both results before mutation in a single-threaded example; production persistence requires appropriate transactions. Checked exceptions require handling or declaration, not necessarily recovery. Try-with-resources closes resources in reverse acquisition order; secondary cleanup failures are normally suppressed on the primary failure. Preserve causes and suppressed exceptions for debugging.

### Idempotency
A timeout does not prove a remote payment failed: the server may have committed before the response was lost. Store a stable request identifier, relevant parameters and the outcome. Repeating the same logical request returns the original outcome; conflicting parameters must be rejected. In production, persistence of the result and payment must be coordinated atomically, concurrent requests must be controlled, and retention must be bounded. An in-memory map is neither durable nor thread-safe.

```mermaid
flowchart TD
 A[Debit request] --> B{Known identifier?}
 B -->|Yes| C{Same parameters?}
 C -->|Yes| D[Return stored receipt]
 C -->|No| E[Reject conflict]
 B -->|No| F[Validate balance]
 F --> G[Apply or decline and store receipt]
```

## Hands-on
[WalletAssessment.java](WalletAssessment.java) — compile with javac --release 21 WalletAssessment.java and run java -ea WalletAssessment. Expected balance: 7500 cents. Inspect javap -c -p 'WalletAssessment$Wallet'. Tests have not been executed.

[Exercises and explained solutions](solutions.md)

## DSA
### Subarray Sum Equals K
Count contiguous subarrays with target sum. Nested loops maintain a running sum in O(n²) time and O(1) space. Optimized: maintain frequencies of earlier prefix sums; for current prefix P, count earlier prefixes P-k. Seed frequency of zero with one, query before inserting. Expected O(n) time and O(n) space. Negative values invalidate ordinary positive-only sliding windows.
### Product of Array Except Self
Brute force multiplies every other element per index in O(n²). Store left products in the output, then traverse backward multiplying by right products. O(n) time, O(1) auxiliary space excluding output. Handle zeros and integer-range assumptions. [Runnable algorithms](WalletAssessment.java).

## Interview assessment
<details><summary>Is Java pass-by-reference?</summary>No. It copies reference values.</details>
<details><summary>Does final make a List immutable?</summary>No. It prevents reference reassignment.</details>
<details><summary>Is Metaspace mandated by the JVM specification?</summary>No; it is a HotSpot implementation detail.</details>
<details><summary>Can unequal objects have identical hash codes?</summary>Yes; collisions are permitted.</details>
<details><summary>Why avoid mutable map keys?</summary>Changing the hash can break lookup.</details>
<details><summary>Does throwing undo a debit?</summary>No; explicit atomicity is needed.</details>
<details><summary>What does addExact do on overflow?</summary>Throws ArithmeticException.</details>
<details><summary>What if both work and close fail?</summary>Work is primary; cleanup is normally suppressed.</details>
<details><summary>Why is a payment timeout ambiguous?</summary>The server may already have committed.</details>
<details><summary>Why seed prefix frequency with zero?</summary>To count subarrays beginning at index zero.</details>
<details><summary>Do private fields guarantee thread safety?</summary>No; compound operations need coordination.</details>
<details><summary>Why bound transaction history?</summary>Reachable entries retain memory.</details>

Mock interview: investigate duplicate charges using correlated request IDs, retry logs and durable idempotency. Discuss concurrent requests, crash recovery and retention. Behavioral practice: use STAR to describe a real reliability defect and its validation.

## Checklist
- [ ] Review execution, references, equality and invariants
- [ ] Compile and run wallet example
- [ ] Complete exercises
- [ ] Solve both DSA problems
- [ ] Complete mock interview and review errors

## References
- [JLS 21](https://docs.oracle.com/javase/specs/jls/se21/html/index.html)
- [JVMS 21](https://docs.oracle.com/javase/specs/jvms/se21/html/index.html)
- [Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/index.html)
