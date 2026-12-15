# Day 1 — Java execution and memory

## Objectives (55 min)
The JDK contains development tools including javac and a runtime. The JVM executes class bytecode; a runtime includes the JVM and libraries. Modern JDK distributions need not ship a separate JRE. Compile with javac; run with java. Class loading, linking (verification, preparation, resolution) and initialization prepare classes. HotSpot interprets and JIT-compiles hot code; GC manages reachable objects.

```mermaid
flowchart TD
 A[Java source] --> B[javac]
 B --> C[Class bytecode]
 C --> D[Class loader and verifier]
 D --> E[Interpreter and JIT]
 E --> F[Machine execution]
```

Each thread has JVM stack frames containing local variables and operand stacks; the heap is shared and logically stores objects and arrays. A reference is a value identifying an object, not necessarily a raw address. JIT optimizations may eliminate allocations. Metaspace is HotSpot native memory for class metadata. Java always passes arguments by value: copying a reference permits mutation of the shared referent, but reassigning the parameter does not change the caller's variable.

Primitive types are boolean, byte, short, char, int, long, float and double. Reference types include classes, arrays and interfaces. Fields receive defaults; local variables must be definitely assigned. Integer overflow wraps for int/long; use Math.addExact where overflow must fail.

## Practice (45 min)
Run the [example](examples/MemoryDemo.java) using `java examples/MemoryDemo.java` from this folder on JDK 21. Predict output first. Then use javac and javap -c to examine bytecode. Modify the example to pass an int and an immutable String; explain differences.

## DSA (55 min)
- [Two Sum](https://leetcode.com/problems/two-sum/): return distinct indices whose values sum to target. Start with O(n²), then a hash map for expected O(n) time and O(n) space.
- [Contains Duplicate](https://leetcode.com/problems/contains-duplicate/): compare sorting (O(n log n)) against a hash set (expected O(n) time, O(n) space).
Attempt before viewing [solutions](solutions.md).

## Interview revision (25 min)
Explain JDK vs JVM; portability of bytecode; stack vs heap; why Java is pass-by-value; what happens when a reference is reassigned; StackOverflowError vs OutOfMemoryError; why GC cannot fix a reachable-object leak. Production scenario: a static collection retaining request objects indefinitely. Diagnose using heap dump and retained-size analysis, then bound or remove the retention.

## References
- https://dev.java/learn/
- https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-2.html
- https://docs.oracle.com/javase/specs/jls/se21/html/jls-4.html

## Checklist
- [ ] Explain execution without notes
- [ ] Run example and inspect bytecode
- [ ] Solve both DSA exercises
- [ ] Answer interview questions aloud
