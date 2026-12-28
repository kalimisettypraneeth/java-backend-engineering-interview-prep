# Day 10 — Streams, lambdas and functional programming

Assigned December 25, 2026. Java 21. 55 minutes reading, 45 coding, 55 DSA, 25 Friday revision.

## Functional programming
A functional interface has one abstract functional method. Predicate tests, Function transforms, Consumer performs an action, Supplier creates a value. Lambdas are target typed; captured local variables must be effectively final, but captured objects can remain mutable. OpenJDK javac commonly uses invokedynamic and LambdaMetafactory. Inspect with javap -c -p -v StreamsPlayground.

## Pipeline mechanics
Collections store data; streams describe computation. Intermediate operations are lazy; terminal operations evaluate the pipeline. Source [10,20,30] → filter greater than 20 → map times two → toList → [60]. Stateless stages can process elements without intermediate lists; sorted and distinct may buffer data. Streams are single use. anyMatch and findFirst can short circuit. Never rely on peek for required side effects.

## Mapping and reduction
map transforms one element into one result; flatMap flattens nested streams, such as wallets into individual payments. Reduction requires an associative operation and compatible identity; subtraction is not associative. Floating point addition can change with grouping. For money use exact minor units and overflow checks. Primitive streams avoid unnecessary boxing.

## Collectors and parallelism
Collectors specify supplier, accumulator, combiner and finisher. Grouping with downstream counting avoids retaining all records. Two-argument toMap rejects duplicate keys; define business merge semantics explicitly. The lab rejects conflicting payment IDs. Stream.toList is unmodifiable; Collectors.toList does not guarantee mutability. Use toCollection(ArrayList::new) when required. Spliterator supports traversal and splitting; OpenJDK commonly uses fork/join machinery. Parallel execution adds coordination overhead and is not automatically faster. Avoid shared mutable state and blocking network calls in parallel streams. Close resource-backed streams such as Files.lines with try-with-resources.

## Coding lab
[Download StreamsPlayground.java](StreamsPlayground.java)

Run javac --release 21 StreamsPlayground.java then java -ea StreamsPlayground. Expected merchant totals: {Amazon=4000, Costco=5000, Target=2000}; final line Checks passed. Execution not verified.

## DSA
Top K Frequent Elements: count frequencies and sort m distinct keys in O(n + m log m); optimize using a bounded min heap in expected O(n + m log(k+1)) time and O(m+k) space. Product Except Self: brute force O(n²); prefix and suffix products O(n) time, O(1) extra space excluding output. Handles zeros; respect integer overflow constraints.

[Exercises and explained solutions](solutions.md)

## Friday assessment
Review lists, hashing, comparator equivalence, PECS, erasure, laziness, collectors and parallel safety. Explain each aloud.

When do intermediate operations normally evaluate?

<details><summary>Reveal answer</summary>Terminal operation — Streams are lazy.</details>

Which operation flattens nested streams?

<details><summary>Reveal answer</summary>flatMap — flatMap combines nested streams.</details>

Which reduction is not associative?

<details><summary>Reveal answer</summary>Subtraction — Grouping changes subtraction results.</details>

Does Stream.toList return a mutable list?

<details><summary>Reveal answer</summary>No — It is unmodifiable.</details>

What does two-argument toMap do with duplicate keys?

<details><summary>Reveal answer</summary>Throws — A merge function is needed.</details>

Does parallelStream guarantee speedup?

<details><summary>Reveal answer</summary>No — Coordination overhead can dominate.</details>

## Checklist
- [ ] Read core concepts (55 min)
- [ ] Compile and run lab (45 min)
- [ ] Complete both DSA problems (55 min)
- [ ] Review interview questions and quiz (25 min)

## References
- [Java 21 Stream API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Stream.html)
- [Collectors](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Collectors.html)
- [Additional 78 practice queries](../../../practice/java-streams/README.md)
