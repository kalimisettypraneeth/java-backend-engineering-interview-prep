---
title: 'Day 11 — JVM architecture and class loading'
---
# Day 11 of 80 — JVM architecture, loading, linking and initialization

Monday, December 28, 2026 | Week 3 | Java 21 | Assigned, not completed.

55 minutes reading, 45 minutes lab, 55 minutes DSA, 25 minutes revision.

[Java source](JvmPlayground.java) · [Explained solutions](solutions.md)

## 1. The virtual machine as a contract

A Java source file expresses a program in a language understood by the compiler. The compiler checks types and translates the program into class files. A class file is a structured binary artifact, not a native executable. It contains instructions, symbolic references, descriptors and attributes. The JVM provides the execution environment that interprets the meaning of these artifacts. This separation allows the same class file to execute on different supported operating systems and processor architectures, subject to compatible Java versions and dependencies. Native libraries and environmental assumptions can still make an application platform-dependent.

The JVM specification defines an abstract machine. HotSpot is one implementation of that machine. Do not confuse an implementation's memory layout, garbage collector or compilation thresholds with language guarantees. For example, the specification describes frames and a logical method area; HotSpot uses native Metaspace for much class metadata. The JVM need not interpret every instruction literally if optimized execution preserves observable semantics.

```text
Source -> javac -> class file -> loader -> runtime structures
                                     -> execution -> machine instructions
```

The arrows show transformations, not a requirement that all classes be loaded before any execution. Applications can discover classes while already running. A JAR is an archive containing classes and resources; it is not itself a class. The classpath tells a loader where to search, while modules add explicit readability and accessibility boundaries. A build tool resolves dependencies during build, but the deployed runtime must still contain compatible artifacts.

## 2. Runtime data areas

Each executing thread has a logical JVM stack. A method invocation creates a frame containing local variables, an operand stack and a reference to its runtime constant pool. The operand stack is the temporary evaluation workspace of bytecode. For example, adding two integer parameters involves loading them from local slots, adding the two operands and returning the result. A reference in a frame can refer to an object in the shared heap. The reference is not the entire object.

The heap is logically shared and holds objects and arrays. The method area holds per-class structures including runtime constant pools and method information. A program counter identifies the current JVM instruction for a non-native method. Native method stacks may support native execution. These are conceptual categories; an optimizer may eliminate allocations or keep values in registers. Stack overflow often indicates excessive recursion, while heap exhaustion indicates inability to satisfy allocation within available heap resources. Neither diagnosis follows from the exception name alone: inspect evidence.

```text
Thread A frame: locals [ref] -> shared heap: Payment
Thread B frame: locals [ref] -----------^
Class metadata: Payment methods and descriptors
```

Two frames can reference the same object. Their local slots are distinct, but mutations of the shared object require appropriate concurrency control. Increasing heap size does not automatically fix native memory exhaustion. A container memory limit applies to the whole process, including thread stacks, native allocations and compiled code.

## 3. Loading and class identity

Loading locates or generates a binary definition and creates a runtime representation. The loader that defines the class is part of its identity. Two plugins may each define a class named example.Payment; those types are distinct even if the byte arrays match. Casting one to the other fails. This explains the seemingly paradoxical error that a class cannot be cast to a class with the same name. The initiating loader requests a class; the defining loader actually defines it. Delegation means these need not be the same.

The standard JDK loader arrangement includes bootstrap, platform and application loaders. The bootstrap loader is represented by null in Class.getClassLoader. A normal ClassLoader.loadClass implementation checks previously loaded classes, delegates to its parent, and then tries its own search. This parent-first policy avoids duplicate definitions of shared APIs. Custom loaders can use different policies; plugin isolation is a legitimate use, but shared interface types should generally be defined by a common parent. The loader is not a security sandbox for arbitrary untrusted code.

```text
Application request
    -> platform parent
        -> bootstrap
    <- if absent, try platform
<- if absent, try application search
```

This is a conceptual search order, not a complete description of every module-aware loader. Arrays are created by the JVM rather than read from a separate array class file. Their loader identity follows their reference component type; primitive arrays have no defining Java loader object.

## 4. Linking

Linking makes a loaded definition usable. Verification checks that class file structures and bytecode satisfy constraints such as valid operand types and control flow. It does not prove that a payment is authorized or that code is free from vulnerabilities. Preparation creates static storage and assigns default values; constant variables receive their specified values as part of initialization before ordinary static initialization code. Resolution converts symbolic references into runtime references, checking compatibility and access. It may be deferred until a reference is used. Verification and preparation must precede initialization, but not every symbolic reference must be resolved first.

Consider a compiled call to a library method charge(long). The class file records the target name and descriptor. If a different library version at runtime removes that method, compilation may have succeeded earlier but resolution can fail with NoSuchMethodError. Rebuilding alone is not enough if the deployment still selects the wrong JAR. Inspect the actual loaded artifact and dependency graph.

## 5. Initialization

Initialization executes class initialization logic, including nonconstant static field initializers and static blocks in textual order. A superclass is initialized before its subclass; certain superinterfaces declaring default methods are also initialized. Ordinary interface initialization does not automatically initialize every superinterface. Creating an instance, calling a static method or accessing a nonconstant static field declared by a type can trigger initialization. A class literal and a compile-time constant access do not normally trigger it. Class.forName with initialize=false requests loading without initialization.

In the lab, reading Child.CONSTANT prints 42 without running either static block. Class.forName returns a Class object and prints Child. Reading Child.value triggers Parent and Child initialization, then prints 7. The JVM coordinates initialization across threads so that other threads do not normally observe a partially initialized class after successful initialization. Recursive initialization by the same thread can still observe default values. Cross-class initialization dependencies can deadlock if two threads each hold one initialization responsibility while waiting for the other.

A static initializer that performs network I/O makes class availability depend on a remote service. If it throws a runtime exception, the first active use typically gets ExceptionInInitializerError; subsequent uses can receive NoClassDefFoundError because the class is erroneous. An Error thrown directly may propagate without wrapping. Prefer explicit startup lifecycle methods for recoverable external work, with timeouts, validation and clear readiness reporting. A static immutable lookup table is a reasonable use of initialization; a database connection retry loop is not.

## 6. Bytecode and execution

Use javap -c -v to inspect instructions and the constant pool. A static final primitive constant can appear as an immediate instruction in the caller, whereas a nonconstant static field is read with getstatic. This creates a compatibility trap: changing a public compile-time constant in a library does not necessarily change existing callers until they are recompiled. Use an accessor method for values intended to vary between library releases.

HotSpot may initially interpret bytecode and compile frequently executed methods using runtime profiles. Optimized code can be deoptimized when assumptions no longer hold. These are implementation strategies, not requirements of the JVM specification. Cold-start latency includes class loading, initialization and compilation, so benchmark startup separately from steady-state throughput. A single stopwatch measurement mixes these costs and may be misleading.

## 7. Production troubleshooting

ClassNotFoundException commonly arises from explicit lookup of an unavailable class. NoClassDefFoundError can indicate a missing runtime dependency or a previously failed initialization. UnsupportedClassVersionError indicates an incompatible class-file version; Java 21 uses major version 65. NoSuchMethodError suggests binary incompatibility, often from conflicting dependency versions. ClassCastException with identical-looking names suggests inspecting defining loaders. Do not catch all LinkageError instances and blindly retry: the runtime configuration may be permanently inconsistent.

Start with the earliest exception, including its cause. Compare java -version with the build target, inspect jar contents, use Maven dependency:tree or Gradle dependencyInsight, and inspect class loading logs with -Xlog:class+load=info. On HotSpot, jcmd PID VM.classloader_stats can help diagnose loader retention. Avoid publishing sensitive paths or configuration in diagnostic logs. Class loaders may remain reachable through threads, thread-local values or static registries; retaining a loader can retain its classes and associated metadata. Fix the ownership lifecycle rather than merely raising the Metaspace limit.

## Lab (45 minutes)

Run javac --release 21 JvmPlayground.java then java -ea JvmPlayground. Expected output: 42, Child, Parent initialized, Child initialized, 7, Checks passed (one per line). Inspect javap -c -p JvmPlayground and javap -c -p 'JvmPlayground$Child'. Explain the difference between constant access and getstatic. Exercise: add a failing static initializer in a separate nested class; catch the first and second active-use errors and compare them. Exercise: replace the constant with Integer.valueOf(42) and predict initialization order. Solutions are separate.

## DSA (55 minutes)

### Valid Parentheses (25 minutes)
Repeatedly removing adjacent matching pairs is a brute-force O(n²) approach. A stack stores unmatched opening brackets. For each closing bracket, reject if the stack is empty or the top is not its matching opening bracket. At the end require an empty stack. The invariant is that the stack represents exactly the unmatched opening brackets in the processed prefix. O(n) time and O(n) space. Test empty input, ([)], and premature closing. [Problem](https://leetcode.com/problems/valid-parentheses/).

### Binary Search (30 minutes)
Linear scan costs O(n). For sorted ascending input, compare the middle value and discard the half that cannot contain the target. Maintain a closed candidate interval [lo,hi]; use lo+(hi-lo)/2 to avoid overflow. O(log n) time, O(1) space. Test empty arrays, one element, absent target and duplicates (any matching index unless first occurrence is requested). [Problem](https://leetcode.com/problems/binary-search/).

## Interview revision (25 minutes)
<details><summary>Can a class be loaded but not initialized?</summary>Yes. Class.forName with initialize=false is a useful demonstration.</details>
<details><summary>Why does the same class name sometimes fail a cast?</summary>Runtime type identity includes its defining loader.</details>
<details><summary>Why avoid remote calls in static initializers?</summary>Failure can poison the class and blocking can delay startup or cause deadlocks.</details>
<details><summary>What is the difference between the JVM method area and Metaspace?</summary>The former is a specification concept; the latter is a HotSpot implementation mechanism.</details>

Behavioral practice: explain how you would investigate a synthetic deployment failing with NoSuchMethodError, including evidence, rollback and prevention.

## Quiz
<div data-study="quiz" data-lesson="day11"></div>
1. Does reading an inlined compile-time constant initialize its declaring class? (Yes / No)
2. What identifies a runtime class? (Name only / Name and defining loader)
3. What does verification check? (Bytecode structural and type safety / Business correctness)
4. When can resolution happen? (Only before initialization / Lazily when needed)
5. What usually follows a failed static initializer on later active use? (Automatic retry / NoClassDefFoundError)
6. Is Metaspace the entire JVM heap? (Yes / No)

## Checklist
<div data-study="checklist" data-lesson="day11"></div>
- [ ] Trace loading, linking and initialization
- [ ] Inspect bytecode with javap
- [ ] Run lab with assertions
- [ ] Diagnose linkage failures
- [ ] Solve Valid Parentheses and Binary Search
- [ ] Review quiz

## References
- [JVMS 21 chapter 5](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-5.html)
- [JLS 21 chapter 12](https://docs.oracle.com/javase/specs/jls/se21/html/jls-12.html)
- [JVMS 21 chapter 2](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-2.html)
