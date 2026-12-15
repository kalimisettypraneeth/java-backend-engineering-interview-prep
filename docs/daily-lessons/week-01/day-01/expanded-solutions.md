# Day 1 — Explained solutions

## Financial calculation

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

BigDecimal fee = new BigDecimal("125.99")
    .multiply(new BigDecimal("0.025"))
    .setScale(2, RoundingMode.HALF_UP);
System.out.println(fee); // 3.15
```

Multiplication gives 3.14975; HALF_UP rounds it to 3.15. Rounding is a business rule; use the rule required by the application.

## DSA solutions

```java
import java.util.*;
class DsaSolutions {
    static int[] twoSum(int[] nums, int target) {
        Map<Long, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            long need = (long) target - nums[i];
            Integer other = seen.get(need);
            if (other != null) return new int[]{other, i};
            seen.put((long) nums[i], i);
        }
        throw new IllegalArgumentException("No solution");
    }
    static boolean containsDuplicate(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int value : nums) if (!seen.add(value)) return true;
        return false;
    }
}
```

Two Sum checks before inserting, so an element cannot match itself; [3,3] still returns distinct indices. Widening before subtraction avoids int overflow. The map records already visited values only. Both algorithms use expected O(n) time and O(n) extra space; hash-operation costs are assumptions, not universal constant-time guarantees. Empty and one-element arrays contain no duplicates. Two Sum throws if no pair exists. Null inputs are outside this example's contract.

## Interview answers

### Question 1

A JDK provides development tools and a runtime. A JRE is the conceptual runtime environment (VM plus libraries); modern distributions need not ship a separate JRE. The JVM executes bytecode and provides runtime services.

### Question 2

javac produces class files that compatible, platform-specific JVMs can execute. Native dependencies, OS assumptions, missing APIs and newer class-file versions can limit portability.

### Question 3

The launcher starts a VM and loads the entry class. Classes are loaded, linked (verified, prepared and resolved as needed), and initialized before applicable use. The entry class is initialized before main; other classes can be loaded later.

### Question 4

javac translates Java source to bytecode before execution. HotSpot's JIT translates frequently executed bytecode into native instructions using runtime profiling and may later deoptimize assumptions.

### Question 5

No. Each argument value is copied. Copying a reference permits shared-object mutation; reassigning the parameter only changes that local variable.

### Question 6

No. A primitive instance field belongs to an object; a primitive local belongs to the logical frame. Optimizations can change physical representation without changing behavior.

### Question 7

Yes. Reachable objects that business logic no longer needs can accumulate, as in an unbounded static collection. GC does not infer application intent.

### Question 8

StackOverflowError commonly indicates excessive call depth on a thread. OutOfMemoryError indicates a failed memory allocation and may involve heap, Metaspace, direct buffers or native thread resources; inspect its message and evidence.

### Question 9

No. Thread stacks, class metadata, compiled code, direct buffers and native libraries also consume process memory. Reserve headroom within a container limit.

### Question 10

Binary floating-point cannot exactly represent many decimal fractions. Use BigDecimal from decimal strings with explicit rounding, or checked integer minor units for a fixed scale.

### Question 11

Yes. If no GC-root path reaches the cycle, all its objects can become eligible. Internal references alone do not keep a cycle alive.

### Question 12

Class loading, initialization, profiling and JIT compilation can add early work. Warm-up is workload-dependent; use representative benchmarks and readiness criteria.

## Production scenario

First check Kubernetes termination reason, exit status and container metrics to confirm OOMKilled rather than a probe failure or rollout. Compare working set/RSS and peak concurrency with the 1 GB limit; 768 MB of maximum heap leaves only about 256 MB for everything else. Correlate GC logs and heap usage with thread count/stacks, direct buffers, Metaspace and native allocations. Use jcmd VM.native_memory summary only if Native Memory Tracking was enabled at startup; supplement it with OS/container metrics because NMT does not cover every native allocation. Check limits, buffer pools, thread pools and unbounded request queues. Reproduce representative peak load, then bound concurrency/buffers and reduce the heap or adjust the container limit based on measured headroom. A container kill can prevent a Java exception or heap dump from being written.

## Quiz answer key

1. **javac** — javac checks and compiles source into class-file bytecode. java launches applications; javap inspects classes; jcmd diagnoses running JVMs.

2. **The reference value is copied** — The reference value is copied into a new parameter variable. Both references may identify one mutable object, but parameter reassignment cannot replace the caller's variable.

3. **-2147483648** — Signed int arithmetic wraps modulo 2^32. Math.addExact detects overflow by throwing instead.

4. **Heap** — The logical heap is shared. A thread has its own JVM stack and program counter; each frame has an operand stack.

5. **Yes** — Reachability from GC roots matters. An entire unreachable cycle can be reclaimed; collection need not happen immediately.

6. **Maximum Java heap size** — -Xmx sets the maximum Java heap, excluding thread stacks, Metaspace, direct buffers and other native memory.

7. **BigDecimal with explicit rounding** — BigDecimal constructed from exact decimal input supports explicit scale and rounding. Fixed-scale integer minor units are another option with overflow checks.

8. **Objects retained through the collection remain reachable** — The collection keeps its elements reachable. Bound retention or remove entries when no longer needed.

9. **O(n)** — One pass with expected constant-time hash operations gives expected O(n) time and O(n) auxiliary space.

10. **Metaspace** — Metaspace is HotSpot's native-memory implementation for much class metadata. The specification describes a logical method area.

