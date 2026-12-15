---
title: 'Day 1 — Java execution, JVM and memory'
---

# Day 1 of 80 — Core Java: Execution, JVM and Memory Fundamentals

Monday, December 14, 2026 | Week 1 | Study duration: 3 hours

Today we begin your senior Java and backend engineering interview preparation from first principles.

Before studying Spring Boot, Vert.x, concurrency or distributed systems, it is essential to understand how Java actually executes code, manages memory and handles objects. These fundamentals will help you understand many advanced engineering concepts later in the program.

Assigned lesson · Week 1 of 16 · Java 21 · 180 minutes

[Original supplied text](source.txt) · [Separate explained solutions](expanded-solutions.md)

Progress below is saved only in this browser. Repository completion changes only after learner confirmation.

## Today's study schedule

Core Java reading material

55 min

Hands-on Java implementation

45 min

Data structures and algorithms

55 min

Interview questions and assessment

25 min

# Part 1 — Core Java reading material

55 minutes · Read sequentially and understand each example before proceeding.

## Chapter 1. Understanding the Java platform

### 1.1 Why does Java exist?

When developers write a computer program, they express instructions using a programming language that humans can understand. However, a computer processor ultimately executes machine instructions.

Different processors, such as ARM and x86, have different instruction sets. Operating systems also provide different interfaces for accessing memory, files, networking and other resources.

A program compiled directly into platform-specific machine code generally requires a compatible processor and operating environment.

Java addresses this problem by introducing an intermediate execution layer called the Java Virtual Machine (JVM).

Instead of compiling Java source code directly into instructions for a particular processor, the Java compiler produces an intermediate representation called bytecode. A compatible JVM executes that bytecode on the target platform.

The same compatible bytecode can execute on different platforms using platform-specific JVM implementations.

This is the foundation of Java's Write Once, Run Anywhere principle.

However, portability has limitations. Applications that depend on native libraries, operating-system-specific file paths, unavailable Java APIs or newer bytecode versions may not run unchanged everywhere.

### 1.2 JDK vs JRE vs JVM

These three terms represent different responsibilities.

| Component | Responsibility                                                  |
| --------- | --------------------------------------------------------------- |
| JDK       | Developing, compiling, running and diagnosing Java applications |
| JRE       | Runtime environment required to execute Java applications       |
| JVM       | Executing bytecode and providing runtime services               |
| `javac`   | Compiling Java source code                                      |
| `java`    | Launching Java applications                                     |
| `javap`   | Inspecting compiled class files                                 |
| `jcmd`    | Diagnosing running JVM processes                                |
| `javadoc` | Generating API documentation                                    |

The JRE is a useful conceptual distinction, although modern Java distributions do not necessarily provide a separately installed JRE.

### 1.3 JVM specification vs implementation

The JVM specification defines how a conforming virtual machine must behave. It describes class file formats, bytecode instructions, runtime data areas and execution semantics.

It does not require every JVM vendor to implement those behaviors using identical internal algorithms.

For example:

| JVM implementation | Description                                                         |
| ------------------ | ------------------------------------------------------------------- |
| HotSpot            | Widely used JVM implementation in OpenJDK                           |
| Eclipse OpenJ9     | Alternative JVM implementation                                      |
| GraalVM            | Java distribution with additional compiler and runtime technologies |

The JVM specification defines the logical heap and stack. It does not mandate a particular object header layout, garbage collector or JIT compilation strategy.

This distinction is important in interviews. An implementation detail of HotSpot should not automatically be described as a universal Java language guarantee.

## Chapter 2. How Java executes a program

Consider the following application.

```
public class HelloJava {

    public static void main(String[] args) {
        int amount = 100;
        int fee = 20;

        int total = amount + fee;

        System.out.println(total);
    }
}
```

Expected output:

```
120
```

Although this program contains only a few instructions, several important processes happen before it produces the result.

### 2.1 Compilation

Save the file as `HelloJava.java`.

```
javac HelloJava.java
```

The compiler performs tasks such as syntax analysis, type checking and bytecode generation.

For example, the following statement cannot compile:

```
int amount = "100";
```

The variable requires an integer value, but the assigned expression is a String. Java's static type system detects the mismatch before the application executes.

Successful compilation produces:

```
HelloJava.class
```

A class file contains more than executable instructions. It includes class metadata, method descriptions, a constant pool and other attributes.

The constant pool contains constants and symbolic information that the JVM can use to resolve references to classes, fields and methods.

### 2.2 Understanding bytecode

Run:

```
javap -c HelloJava
```

A representative portion of the generated bytecode looks like this:

```
bipush        100
istore_1
bipush        20
istore_2
iload_1
iload_2
iadd
istore_3
```

The JVM uses a stack-based instruction model.

| Instruction | Meaning                                |
| ----------- | -------------------------------------- |
| `bipush`    | Push a small integer constant          |
| `istore`    | Store an integer in a local variable   |
| `iload`     | Load an integer onto the operand stack |
| `iadd`      | Add two integer values                 |

### Interactive bytecode execution

<div data-study="bytecode"></div>

The operand stack is a logical part of a JVM method frame. It is not the same thing as the entire thread stack.

### 2.3 Class loading

When you execute:

```
java HelloJava
```

The JVM must locate and prepare the required classes.

The class loading lifecycle has three broad stages: loading, linking and initialization.

Verification, preparation and resolution belong to linking. Resolution may occur lazily rather than strictly at the position shown.

Loading: The JVM obtains the class representation from a source such as a class file or JAR.

Verification: The JVM checks that the class file satisfies structural and bytecode constraints. This helps prevent invalid operations, such as treating incompatible values as the wrong type.

Preparation: Static fields are established with their initial values, normally default values at this stage.

Resolution: Symbolic references to classes, fields and methods are resolved into usable runtime references.

Initialization: Class initialization logic executes, including relevant static field initializers and static blocks.

Consider:

```
public class InitializationDemo {

    static int amount = 100;

    static {
        System.out.println("Class initialized");
        amount += 50;
    }

    public static void main(String[] args) {
        System.out.println(amount);
    }
}
```

Expected output:

```
Class initialized
150
```

The static initialization logic runs before the application's `main()` method executes.

### 2.4 Class loaders

Modern Java commonly uses the following built-in class loader hierarchy.

Built-in class loaders generally delegate loading requests toward their parent before attempting their own lookup.

A class's runtime identity depends on both its binary name and its defining class loader. Consequently, two classes with identical names loaded by different defining class loaders may be treated as different types.

This becomes relevant when debugging application servers, plugin architectures, framework dependencies and class loader memory leaks.

### 2.5 Interpreter and JIT compiler

The JVM does not necessarily execute every method using the same strategy.

HotSpot can initially interpret bytecode. As execution continues, it gathers runtime profiling information, such as which methods are called frequently.

Frequently executed code may be compiled into native machine instructions by the Just-In-Time compiler (JIT).

JIT optimizations can include method inlining, elimination of unnecessary computations and escape-analysis-based allocation elimination.

Method inlining means replacing a method call with an equivalent optimized implementation of the method's body, potentially enabling further optimizations.

### 2.6 Production relevance: JVM warm-up

Imagine deploying a new Spring Boot or Vert.x service.

Initially, the JVM may still be loading classes, collecting profiling information and compiling frequently used code. Early requests can therefore exhibit different latency characteristics from requests handled after warm-up.

Early requests may take longer as classes load and hot methods compile; steady-state latency depends on the workload.

Illustrative JVM warm-up behavior, not measured benchmark results. Actual latency depends on workload, application and JVM configuration.

This is one reason why a single execution of a Java method is not a reliable performance benchmark.

Later, we will learn to use JMH — Java Microbenchmark Harness — to account for warm-up, compiler optimization and other benchmarking pitfalls.

## Chapter 3. Java data types

Java divides types into two fundamental categories: primitive types and reference types.

### 3.1 Primitive data types

Primitive variables directly represent primitive values.

| Type      | Width                            | Default field value |
| --------- | -------------------------------- | ------------------- |
| `byte`    | 8 bits                           | 0                   |
| `short`   | 16 bits                          | 0                   |
| `int`     | 32 bits                          | 0                   |
| `long`    | 64 bits                          | 0L                  |
| `float`   | 32 bits                          | 0.0f                |
| `double`  | 64 bits                          | 0.0                 |
| `char`    | 16 bits                          | Unicode U+0000      |
| `boolean` | Not specified as a storage width | false               |

The listed widths describe the primitive value representations, not necessarily the amount of physical memory consumed by every variable or object field.

```
int age = 29;
long transactionId = 9876543210L;
double interestRate = 4.99;
boolean approved = true;
char grade = 'A';
```

A `char` represents a UTF-16 code unit, not necessarily an entire Unicode character. Some characters require two code units.

### 3.2 Integer overflow

Every fixed-width integer type has a limited range.

For a signed 32-bit integer:

`−2^31 ≤ x ≤ 2^31 − 1`

This means an `int` can represent values between −2,147,483,648 and 2,147,483,647.

```
int maximum = Integer.MAX_VALUE;

System.out.println(maximum);
System.out.println(maximum + 1);
```

Expected output:

```
2147483647
-2147483648
```

Java integer arithmetic can overflow without throwing an exception.

### Explore integer overflow

<div data-study="overflow"></div>

When overflow must be detected, use:

```
int result = Math.addExact(Integer.MAX_VALUE, 1);
```

This throws an `ArithmeticException`.

In backend systems, overflow can affect counters, monetary calculations, transaction amounts, timestamps and capacity calculations.

Using `long` increases the available range but does not eliminate overflow entirely.

### 3.3 Floating-point precision

Binary floating-point values cannot represent every decimal fraction exactly.

```
double result = 0.1 + 0.2;

System.out.println(result);
System.out.println(result == 0.3);
```

Expected output:

```
0.30000000000000004
false
```

For financial applications, decimal arithmetic is frequently more appropriate.

```
import java.math.BigDecimal;

BigDecimal amount = new BigDecimal("0.1");
BigDecimal fee = new BigDecimal("0.2");

BigDecimal total = amount.add(fee);

System.out.println(total);
```

Expected output:

```
0.3
```

Use `BigDecimal` with explicit rounding rules where necessary. Another valid approach for fixed-scale currencies is representing monetary amounts in integer minor units, such as cents, with appropriate overflow checks.

Avoid constructing a `BigDecimal` directly from an imprecise `double` when exact decimal input is intended.

### 3.4 Reference types

A reference variable contains a reference value that identifies an object, or `null`.

```
class Account {
    int balance = 100;
}

Account account = new Account();
```

The expression `new Account()` creates an object and returns a reference to it. The variable `account` stores that reference.

It does not contain a complete copy of the object.

The label Reference A is a conceptual identifier. Java does not expose ordinary object references as raw memory addresses.

### 3.5 Aliasing

Aliasing occurs when multiple reference variables identify the same object.

```
Account first = new Account();

Account second = first;

second.balance = 500;

System.out.println(first.balance);
```

Expected output:

```
500
```

No second Account object was created. Only the reference value was copied.

Two independent variables share one mutable object.

Aliasing is particularly important in enterprise applications because objects are frequently passed between controllers, services, repositories and asynchronous callbacks.

If one component mutates a shared object unexpectedly, other components may observe the changed state.

This is one reason immutable objects are useful in concurrent and reactive systems.

### 3.6 Wrapper classes and autoboxing

Java provides object representations of primitive values.

| Primitive | Wrapper   |
| --------- | --------- |
| `int`     | Integer   |
| `long`    | Long      |
| `double`  | Double    |
| `boolean` | Boolean   |
| `char`    | Character |

```
int primitive = 100;

Integer wrapper = primitive; // Boxing

int result = wrapper;       // Unboxing
```

Boxing converts a primitive value into its wrapper representation. Unboxing extracts the primitive value.

A common failure occurs when unboxing a null reference:

```
Integer amount = null;

int total = amount;
```

This throws a `NullPointerException`.

In production, this can happen when an API or database returns an optional numeric field and the application assumes that it is always present.

Wrapper objects can also introduce allocation and memory overhead. We will examine these implications when studying collections and JVM performance.

## Chapter 4. JVM memory architecture

A running Java application needs memory for objects, method execution, class information, compiled code and runtime infrastructure.

The JVM specification describes several logical runtime data areas.

Logical JVM runtime areas. Native method stacks are implementation-dependent; physical memory organization may differ.

### 4.1 Stack memory

Each Java thread has its own logical JVM stack.

Whenever a method is invoked, a new method frame is created. When the method returns, its frame is removed.

A frame contains local variables, an operand stack and information required to execute and return from the method.

Consider:

```
public class StackDemo {

    public static void main(String[] args) {
        int result = calculate(100);
        System.out.println(result);
    }

    static int calculate(int amount) {
        return addFee(amount, 20);
    }

    static int addFee(int amount, int fee) {
        return amount + fee;
    }
}
```

### Interactive method call stack

<div data-study="stack"></div>

The stack follows a Last-In, First-Out (LIFO) model. The most recently invoked method is the first one to return under normal nested execution.

### 4.2 StackOverflowError

Consider a recursive method without a terminating condition:

```
static void recursiveCall() {
    recursiveCall();
}
```

Each invocation requires another logical method frame. Eventually, the thread exceeds its permitted stack capacity.

The JVM throws:

```
java.lang.StackOverflowError
```

Common causes include uncontrolled recursion, cyclic method invocation and excessively deep recursive algorithms.

Increasing the thread stack size may accommodate legitimate deep recursion, but it does not correct infinite recursion.

### 4.3 Heap memory

The heap is the logical runtime area from which class instances and arrays are allocated.

Unlike thread stacks, the heap is shared among threads.

```
Account first = new Account();
Account second = new Account();
```

These expressions create two distinct objects in the Java object model.

Objects may outlive the method that created them.

```
static Account createAccount() {
    Account account = new Account();
    return account;
}
```

When `createAccount()` returns, its frame is removed. However, the returned Account object can remain reachable through the caller's reference.

An object's lifetime is therefore not necessarily tied to the lifetime of the method that created it.

### 4.4 Stack vs heap comparison

| Characteristic        | JVM stack                  | Heap                |
| --------------------- | -------------------------- | ------------------- |
| Ownership             | Per thread                 | Shared              |
| Logical contents      | Method frames              | Objects and arrays  |
| Lifetime              | Method/thread execution    | Object reachability |
| Management            | Frame creation and removal | Garbage collector   |
| Common failure        | StackOverflowError         | OutOfMemoryError    |
| HotSpot configuration | `-Xss`                     | `-Xms`, `-Xmx`      |

A common interview misconception is that primitives are always stored on the stack and references are always stored on the stack.

Consider:

```
class Customer {
    int age;
    Account account;
}
```

Here, both `age` and `account` are instance fields belonging to a Customer object. They are not automatically local variables in a thread stack frame.

The more accurate distinction is between where a variable belongs and what kind of value it represents.

### 4.5 Method area and Metaspace

The method area is a logical JVM runtime area associated with per-class information, such as method metadata and runtime constant pools.

HotSpot uses Metaspace, which is allocated from native memory, for much of its class metadata.

Metaspace is an implementation concept. It should not be treated as an exact synonym for every aspect of the JVM specification's method area.

Applications that dynamically generate or load large numbers of classes can experience Metaspace pressure.

```
java.lang.OutOfMemoryError: Metaspace
```

This may occur in systems with class loader leaks, repeated dynamic class generation or incorrect application redeployment behavior.

### 4.6 Heap size is not total process memory

This is a particularly important production concept.

A Java process configured with:

```
java -Xmx512m MyApplication
```

does not necessarily consume only 512 MB of total process memory.

Additional memory may be consumed by thread stacks, class metadata, compiled code, direct byte buffers, garbage collector infrastructure and native libraries.

### Illustrative Java process memory

Java heap

512 MB

Thread stacks

80 MB

Metaspace

70 MB

Direct buffers

100 MB

Code cache and other native memory

60 MB

Illustrative total

# 822 MB

Hypothetical memory accounting example, not measured RSS. Actual committed and resident memory can differ.

This matters when deploying Java microservices into Kubernetes containers with memory limits.

A container can be terminated for exceeding its memory limit even when the Java heap has not reached `-Xmx`.

Reactive networking frameworks can also use off-heap buffers, making total process memory particularly important when diagnosing Vert.x and Netty applications.

## Chapter 5. Java object lifetime and garbage collection

### 5.1 Why garbage collection exists

In languages that require manual memory management, developers may need to explicitly release allocated memory.

Java instead provides automatic memory management through garbage collection.

The garbage collector identifies objects that are no longer reachable through relevant live references and may reclaim their memory.

```
Account account = new Account();

account = null;
```

If no other live reference reaches the original Account object, it may become eligible for garbage collection.

Eligibility does not mean immediate collection.

### 5.2 GC roots and reachability

Garbage collectors determine object reachability by examining references starting from roots.

Examples of roots include live thread references, certain static references and JNI references.

### Interactive garbage collection model

<div data-study="gc"></div>

Objects can reference each other in a cycle and still be eligible for garbage collection if the entire cycle becomes unreachable from GC roots.

Java garbage collection is not simply reference counting.

### 5.3 Can Java have memory leaks?

Yes. Garbage collection cannot determine whether your business logic still needs a reachable object.

Consider:

```
import java.util.ArrayList;
import java.util.List;

public class RequestTracker {

    private static final List<byte[]> requests =
            new ArrayList<>();

    public static void trackRequest(byte[] payload) {
        requests.add(payload);
    }
}
```

Every request payload is retained in a static collection.

If the application continuously receives requests and never removes old entries, the collection grows indefinitely.

The garbage collector cannot reclaim those arrays while they remain reachable through the collection.

A production fix might involve a bounded cache, retaining only aggregate metrics, introducing expiration or removing entries when processing completes.

### 5.4 Production troubleshooting

If a Java application's memory usage increases continuously, a senior engineer should distinguish several possibilities:

| Symptom                           | Potential explanation                    |
| --------------------------------- | ---------------------------------------- |
| Heap usage rises after each GC    | Retained objects or memory leak          |
| Heap stable, process memory grows | Native memory or direct buffers          |
| Thread count increases            | Thread leak or uncontrolled concurrency  |
| Metaspace increases               | Class loading or class loader retention  |
| Frequent garbage collections      | Allocation pressure or insufficient heap |

Useful diagnostic commands include:

```
jcmd -l
```

List visible Java processes.

```
jcmd <PID> GC.heap_info
```

Inspect heap information.

```
jcmd <PID> Thread.print
```

Inspect thread stacks.

```
jcmd <PID> GC.class_histogram
```

Inspect object counts and sizes by class.

Some diagnostic commands can impose significant overhead. Heap dumps may contain sensitive application data and must be handled securely.

We will perform deeper JVM diagnostics during Week 3.

## Chapter 6. Java is always pass-by-value

This is one of the most important Java interview concepts.

When a method is called, the argument values are copied into its parameter variables.

For primitives, the copied value is a primitive value. For references, the copied value is a reference.

### 6.1 Passing primitive values

```
public class PrimitiveDemo {

    static void change(int number) {
        number = 500;
    }

    public static void main(String[] args) {
        int amount = 100;

        change(amount);

        System.out.println(amount);
    }
}
```

Expected output:

```
100
```

The method receives a copy of the value 100. Reassigning `number` does not modify `amount`.

### 6.2 Passing reference values

```
class Account {
    int balance = 100;
}

public class ReferenceDemo {

    static void change(Account account) {
        account.balance = 500;
    }

    public static void main(String[] args) {
        Account original = new Account();

        change(original);

        System.out.println(original.balance);
    }
}
```

Expected output:

```
500
```

The reference was copied, but both references identify the same object. The method changes the object's state rather than the caller's reference variable.

### 6.3 Reassigning a reference parameter

```
static void replace(Account account) {
    account = new Account();
    account.balance = 999;
}
```

Calling this method does not replace the caller's original reference.

### Interactive pass-by-value demonstration

<div data-study="references"></div>

The correct senior-level interview explanation is:

Java always passes arguments by value. When an argument is an object reference, the reference value is copied. This permits mutation of the referenced object but does not permit reassignment of the caller's variable through the parameter.

### 6.4 Why swapping references does not work

```
static void swap(Account a, Account b) {
    Account temp = a;
    a = b;
    b = temp;
}
```

The method swaps its own local copies of the references. It does not swap the caller's variables.

If the caller needs replacement values, the method must return them or modify an appropriate shared container.

### 6.5 Why Strings behave differently

Consider:

```
static void change(String name) {
    name = name + " Java";
}

public static void main(String[] args) {
    String name = "Learn";

    change(name);

    System.out.println(name);
}
```

Expected output:

```
Learn
```

Strings are immutable. Concatenation produces a resulting String value rather than modifying the existing String's contents.

The parameter is reassigned, but the caller's reference is unaffected.

String immutability and the String pool will be covered in depth later this week.

## Chapter 7. Advanced reading — JVM optimization and common misconceptions

Optional appendix · Read after the core chapters if time permits.

### Escape analysis

The JVM specification provides a logical model in which objects and arrays are allocated from the heap. However, a JVM implementation may optimize away an allocation when it can prove that the object's observable behavior is preserved.

```
static int calculate() {
    Point point = new Point(10, 20);

    return point.x + point.y;
}
```

If HotSpot determines that the object does not escape the relevant execution scope, it may eliminate the allocation and operate directly on the individual values.

This optimization is associated with escape analysis and scalar replacement.

It is inaccurate to claim that every object created using `new` necessarily results in a physical heap allocation after JIT optimization.

It is also inaccurate to assume that HotSpot always moves such objects onto the stack.

### Common misconceptions

| Misconception                                  | Correct understanding                                      |
| ---------------------------------------------- | ---------------------------------------------------------- |
| Java passes objects by reference               | Java copies reference values                               |
| All primitives live on the stack               | Primitive fields may belong to heap objects                |
| All objects must physically be allocated       | JIT optimization can eliminate allocations                 |
| Garbage collection prevents all leaks          | Reachable but unwanted objects can accumulate              |
| `-Xmx` controls all JVM memory                 | It limits Java heap size                                   |
| JIT and javac are identical                    | They compile different representations at different stages |
| Calling `System.gc()` guarantees collection    | It is a request, not a guaranteed immediate collection     |
| Setting a reference to null deletes the object | Other references may keep it reachable                     |

# Part 2 — Hands-on Java programming

45 minutes · Implement and run the following exercises yourself.

## Exercise 1. Prepare your development environment

On your Mac, open a terminal and verify:

```
java -version
javac -version
git --version
```

Use Java 21 as the primary version for this program.

Clone your study repository if you haven't already:

```
git clone https://github.com/kalimisettypraneeth/java-backend-engineering-interview-prep.git

cd java-backend-engineering-interview-prep
```

Retrieve existing updates:

```
git pull origin master
```

## Exercise 2. Implement a memory playground

Create `MemoryPlayground.java`.

```

public class MemoryPlayground {

    static class Account {

        private long balance;

        Account(long balance) {
            this.balance = balance;
        }

        void deposit(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                    "Amount must be positive"
                );
            }

            balance = Math.addExact(balance, amount);
        }

        long getBalance() {
            return balance;
        }
    }

    static void changePrimitive(int amount) {
        amount += 50;
    }

    static void changeAccount(Account account) {
        account.deposit(50);

        account = new Account(999);

        System.out.println(
            "Inside method: " + account.getBalance()
        );
    }

    public static void main(String[] args) {

        int amount = 100;

        changePrimitive(amount);

        System.out.println("Primitive: " + amount);

        Account account = new Account(100);

        changeAccount(account);

        System.out.println(
            "Original account: " + account.getBalance()
        );

        Account alias = account;

        alias.deposit(25);

        System.out.println(
            "After alias mutation: " + account.getBalance()
        );

        if (amount != 100 || account.getBalance() != 175) {
            throw new AssertionError("Unexpected result");
        }

        System.out.println("Checks passed");
    }
}

```

Compile and execute:

```
javac MemoryPlayground.java

java MemoryPlayground
```

Before running the application, write down your predicted output.

<details markdown="1"><summary>Reveal expected output</summary>

```text
Primitive: 100
Inside method: 999
Original account: 150
After alias mutation: 175
Checks passed
```

</details>

Inspect its bytecode:

```
javap -c -p MemoryPlayground
```

Try identifying the instructions corresponding to object creation, method invocation, local variable storage and method return.

## Exercise 3. Financial calculation and overflow

```

import java.math.BigDecimal;

public class AmountDemo {

    public static void main(String[] args) {

        double floatingTotal = 0.1 + 0.2;

        BigDecimal decimalTotal =
            new BigDecimal("0.1")
                .add(new BigDecimal("0.2"));

        System.out.println(floatingTotal);
        System.out.println(decimalTotal);

        try {
            Math.addExact(Integer.MAX_VALUE, 1);
        } catch (ArithmeticException exception) {
            System.out.println("Overflow detected");
        }
    }
}

```

Expected output:

```
0.30000000000000004
0.3
Overflow detected
```

Modify the example to calculate a transaction fee of 2.5% on a synthetic payment of $125.99. Round the fee to two decimal places using an explicit rounding mode.

[View exercise solution](expanded-solutions.md#financial-calculation)

# Part 3 — Data structures and algorithms

55 minutes · Attempt both problems before reading the solutions.

## Introduction to time and space complexity

Time complexity describes how the amount of computational work grows as input size increases.

Space complexity describes how additional memory requirements grow with input size.

Big-O notation expresses asymptotic upper bounds, commonly used to describe algorithm growth.

Compare linear `n`, linearithmic `n log n`, and quadratic `n²` work as input grows.

Illustrative growth functions. These are not measured execution times.

| Input size | Linear work | Quadratic work |
| ---------- | ----------- | -------------- |
| 100        | 100         | 10,000         |
| 1,000      | 1,000       | 1,000,000      |
| 100,000    | 100,000     | 10,000,000,000 |

The difference becomes significant as input sizes grow.

## Problem 1 — Two Sum

Easy

30 minutes · Arrays and hashing

[Open LeetCode Problem 1](https://leetcode.com/problems/two-sum/)

Given an array of integers and a target, return the indices of two distinct elements whose sum equals the target.

```
Input: nums = [2, 7, 11, 15]
Target: 9

Output: [0, 1]
```

### Brute-force approach

Compare every element with every subsequent element.

```
static int[] twoSumBruteForce(int[] nums, int target) {

    for (int i = 0; i < nums.length; i++) {

        for (int j = i + 1; j < nums.length; j++) {

            if ((long) nums[i] + nums[j] == target) {
                return new int[]{i, j};
            }
        }
    }

    throw new IllegalArgumentException("No solution");
}
```

Time complexity is O(n²). Auxiliary space complexity is O(1).

The inner loop begins at `i + 1` so the algorithm does not use the same element twice.

### Optimized approach

Instead of repeatedly searching for another element, store previously visited values and their indices in a HashMap.

For every number, calculate the complement:

`complement = target − currentNumber`

### Two Sum — step-by-step visualization

<div data-study="two-sum"></div>

[Reveal optimized Java solution](expanded-solutions.md#dsa-solutions)

Test cases:

| Input         | Target | Expected |
| ------------- | ------ | -------- |
| `[2,7,11,15]` | 9      | `[0,1]`  |
| `[3,2,4]`     | 6      | `[1,2]`  |
| `[3,3]`       | 6      | `[0,1]`  |
| `[-3,4,3,90]` | 0      | `[0,2]`  |

The key interview insight is that additional memory can eliminate repeated searching. This is a classic time-space trade-off.

## Problem 2 — Contains Duplicate

Easy

25 minutes · Arrays and HashSet

[Open LeetCode Problem 217](https://leetcode.com/problems/contains-duplicate/)

Given an integer array, determine whether any value appears more than once.

```
Input: [1, 2, 3, 1]
Output: true

Input: [1, 2, 3, 4]
Output: false
```

There are three natural approaches.

| Approach                        | Time          | Auxiliary space                   |
| ------------------------------- | ------------- | --------------------------------- |
| Nested loops                    | O(n²)         | O(1)                              |
| Sorting and adjacent comparison | O(n log n)    | Depends on sorting implementation |
| HashSet                         | Expected O(n) | O(n)                              |

Sorting brings duplicate values next to each other, but sorting the original array changes its ordering. If that ordering must be preserved, create a copy or use another approach.

A HashSet stores unique values and can efficiently determine whether a value has already been encountered.

[Reveal Java solution](expanded-solutions.md#dsa-solutions)

Test with empty arrays, one element, repeated negative values, all unique elements and duplicates at the beginning or end.

# Part 4 — Senior Java interview preparation

25 minutes · Attempt to answer each question aloud before revealing the answer.

1\. What is the difference between JDK, JRE and JVM?

<details markdown="1"><summary>Show answer</summary>

A JDK provides development tools and a runtime. A JRE is the conceptual runtime environment (VM plus libraries); modern distributions need not ship a separate JRE. The JVM executes bytecode and provides runtime services.

</details>

2\. How is Java platform independent?

<details markdown="1"><summary>Show answer</summary>

javac produces class files that compatible, platform-specific JVMs can execute. Native dependencies, OS assumptions, missing APIs and newer class-file versions can limit portability.

</details>

3\. What happens when a Java application starts?

<details markdown="1"><summary>Show answer</summary>

The launcher starts a VM and loads the entry class. Classes are loaded, linked (verified, prepared and resolved as needed), and initialized before applicable use. The entry class is initialized before main; other classes can be loaded later.

</details>

4\. What is the difference between javac and JIT?

<details markdown="1"><summary>Show answer</summary>

javac translates Java source to bytecode before execution. HotSpot's JIT translates frequently executed bytecode into native instructions using runtime profiling and may later deoptimize assumptions.

</details>

5\. Is Java pass-by-reference?

<details markdown="1"><summary>Show answer</summary>

No. Each argument value is copied. Copying a reference permits shared-object mutation; reassigning the parameter only changes that local variable.

</details>

6\. Are all primitives stored on the stack?

<details markdown="1"><summary>Show answer</summary>

No. A primitive instance field belongs to an object; a primitive local belongs to the logical frame. Optimizations can change physical representation without changing behavior.

</details>

7\. Can a Java application have memory leaks?

<details markdown="1"><summary>Show answer</summary>

Yes. Reachable objects that business logic no longer needs can accumulate, as in an unbounded static collection. GC does not infer application intent.

</details>

8\. What is the difference between StackOverflowError and OutOfMemoryError?

<details markdown="1"><summary>Show answer</summary>

StackOverflowError commonly indicates excessive call depth on a thread. OutOfMemoryError indicates a failed memory allocation and may involve heap, Metaspace, direct buffers or native thread resources; inspect its message and evidence.

</details>

9\. Does -Xmx512m limit total Java process memory to 512 MB?

<details markdown="1"><summary>Show answer</summary>

No. Thread stacks, class metadata, compiled code, direct buffers and native libraries also consume process memory. Reserve headroom within a container limit.

</details>

10\. Why should financial applications avoid double for exact decimal amounts?

<details markdown="1"><summary>Show answer</summary>

Binary floating-point cannot exactly represent many decimal fractions. Use BigDecimal from decimal strings with explicit rounding, or checked integer minor units for a fixed scale.

</details>

11\. Can objects reference each other and still be garbage collected?

<details markdown="1"><summary>Show answer</summary>

Yes. If no GC-root path reaches the cycle, all its objects can become eligible. Internal references alone do not keep a cycle alive.

</details>

12\. Why can the first requests to a Java service be slower?

<details markdown="1"><summary>Show answer</summary>

Class loading, initialization, profiling and JIT compilation can add early work. Warm-up is workload-dependent; use representative benchmarks and readiness criteria.

</details>

## Production scenario — senior-level question

Your Java backend application is deployed in Kubernetes with a 1 GB container memory limit. The maximum Java heap is configured to 768 MB. The service is periodically terminated under high concurrency, but application logs do not show a Java heap OutOfMemoryError.

How would you investigate?

<details markdown="1"><summary>View recommended interview answer</summary>

First check Kubernetes termination reason, exit status and container metrics to confirm OOMKilled rather than a probe failure or rollout. Compare working set/RSS and peak concurrency with the 1 GB limit; 768 MB of maximum heap leaves only about 256 MB for everything else. Correlate GC logs and heap usage with thread count/stacks, direct buffers, Metaspace and native allocations. Use jcmd VM.native_memory summary only if Native Memory Tracking was enabled at startup; supplement it with OS/container metrics because NMT does not cover every native allocation. Check limits, buffer pools, thread pools and unbounded request queues. Reproduce representative peak load, then bound concurrency/buffers and reduce the heap or adjust the container limit based on measured headroom. A container kill can prevent a Java exception or heap dump from being written.

</details>

# Day 1 — Knowledge assessment

### Day 1 quiz

<div data-study="quiz"></div>

[Quiz answers with explanations](expanded-solutions.md#quiz-answer-key)

# Official reading references

Today's material uses Java 21 as its baseline. These official references are available for further study; you do not need to read the complete specifications today.

| Resource                                                                                                                                | Relevant material                       |
| --------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| [Dev.java](https://dev.java/learn/)                                                                              | Java fundamentals                       |
| [JVM Specification — Chapter 2](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-2.html)                 | JVM architecture and runtime data areas |
| [JVM Specification — Chapter 5](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-5.html)                 | Loading, linking and initialization     |
| [Java Language Specification — Chapter 4](https://docs.oracle.com/javase/specs/jls/se21/html/jls-4.html)         | Primitive and reference types           |
| [Java Language Specification — Chapter 15](https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html)       | Expressions and method invocation       |
| [Java 21 BigDecimal API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html) | Decimal arithmetic                      |
| [Java 21 javap documentation](https://docs.oracle.com/en/java/javase/21/docs/specs/man/javap.html)               | Bytecode inspection                     |
| [Java 21 jcmd documentation](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jcmd.html)                 | JVM diagnostics                         |

# Daily completion checklist

### Day 1 progress

<div data-study="checklist"></div>

Your checks stay on this device; they do not update PROGRESS.md or send data.

## Repository lesson

This lesson was imported from the supplied Day 1 text. All examples use synthetic data. The original pasted text is retained as source.txt; missing answer panels and interactive controls have been rebuilt for the study site.

## Tomorrow's lesson — Day 2

Object-Oriented Programming: Classes, Objects and Internal Behavior

We will cover classes and objects, constructors, initialization order, encapsulation, inheritance, polymorphism, abstraction, method overloading, method overriding, composition and the underlying mechanics of dynamic method dispatch.

DSA preparation will continue with Valid Anagram and Group Anagrams.

For today, concentrate on understanding the execution and memory models rather than memorizing definitions. These concepts will form the foundation for concurrency, Spring dependency injection, reactive programming and production performance troubleshooting.
## Memory and execution diagrams

```mermaid
flowchart LR
 source[Java source] --> compiler[javac]
 compiler --> bytecode[Class bytecode]
 bytecode --> loader[Loading and linking]
 loader --> init[Initialization]
 init --> runtime[Interpreter and JIT]
 runtime --> machine[Machine execution]
```

Loading obtains class representations; linking includes verification, preparation and resolution. Resolution can be lazy. Initialization executes class initialization logic before applicable use.

```mermaid
flowchart LR
 caller[Caller reference] --> a[Account A: balance 150]
 parameter[Copied parameter after reassignment] --> b[Account B: balance 999]
```

Both references initially identified Account A. Mutation updated A; reassignment changed only the parameter to identify B. Returning from the method leaves the caller referring to A.

```mermaid
flowchart TD
 root[GC root] --> a[Object A]
 a --> b[Object B]
 b --> c[Object C]
 c --> b
 d[Object D: unreachable]
```

A, B and C remain reachable from a root. D is eligible for collection. Removing the root-to-A path makes A and the B/C cycle eligible if no other live path reaches them.

