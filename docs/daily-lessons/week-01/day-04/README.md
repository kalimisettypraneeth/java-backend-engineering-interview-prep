---
title: 'Day 4 — Exceptions, Resource Management and Failure Design'
---

# Day 4 of 80 — Exceptions, Resource Management and Failure Design

Thursday, December 17, 2026 | Java 21 | 180 minutes

| Activity | Minutes |
|---|---:|
| Core reading | 55 |
| Java playground | 45 |
| DSA: sliding windows | 55 |
| Interview revision | 25 |

[Runnable Java example](FailurePlayground.java) · [Exercises and explained solutions](solutions.md)

## 1. Failure as part of a method contract

A method has a normal outcome and may have an abrupt outcome. Consider a wallet debit: the amount is valid, the wallet exists and the balance is sufficient. If any assumption fails, returning a normal success value would misrepresent the state of the system. An exception is an object representing an abnormal completion, with a type, optional message, cause and diagnostic stack trace. Throwing it transfers control away from the ordinary sequence of statements. It does not automatically undo earlier effects.

A return code is another way to represent failure, but callers can accidentally ignore it. Exceptions separate the normal path from handling logic and can travel through intermediate methods that cannot resolve the problem. Conversely, a routine business decision such as a declined payment may be clearer as a typed result rather than an exception. A result can explicitly distinguish approved, declined and unavailable; a boolean alone loses the reason. Decide according to the contract, not whether the word error sounds serious.

Imagine an HTTP handler calling a wallet service, which calls a repository, which calls a database driver. The driver knows that a connection failed, but it does not know whether the request should be retried, whether the user should see an error or whether an operation already committed. A useful architecture lets the driver report the failure, the repository translate it into an abstraction meaningful to its callers, and the outer boundary decide what response to send. This avoids scattering transport-specific policy throughout business logic.

## 2. Throwable hierarchy and compile-time checking

```mermaid
flowchart TD
 T[Throwable] --> E[Error]
 T --> X[Exception]
 X --> R[RuntimeException]
 X --> I[IOException]
 X --> S[SQLException]
 R --> N[NullPointerException]
 R --> A[IllegalArgumentException]
 E --> O[OutOfMemoryError]
```

Throwable is the common ancestor of values Java can throw. Error and RuntimeException families are unchecked. Other Throwable subclasses are checked. Checked means the compiler enforces handling or declaration of possible checked failures; it does not mean the compiler predicts when a failure occurs. An IOException can happen during execution because a disk or network is unavailable. NullPointerException can happen during execution because a reference is null. Both are runtime events, but only the first belongs to a checked family.

```java
static String read(java.nio.file.Path p) throws java.io.IOException {
    return java.nio.file.Files.readString(p);
}
```

The throws clause is a declaration, not an instruction to throw. The throw statement actually initiates abrupt completion. A caller can catch IOException, declare it in its own contract, or translate it into another exception while retaining the cause. An unchecked exception may also be declared for documentation, but the compiler does not require callers to catch it.

Errors such as OutOfMemoryError often indicate conditions where ordinary recovery is unreliable. Do not catch Throwable as a general business-error policy. Some infrastructure boundaries deliberately handle certain Errors for cleanup or reporting, but must not assume normal operation can continue. Likewise, checked does not mean recoverable and unchecked does not mean unrecoverable. A NumberFormatException can be handled at an input boundary, while a checked disk failure may make an operation impossible.

An overriding method cannot introduce a checked exception broader than the contract it implements. Imagine a caller holding an interface reference whose method declares IOException. If an implementation could suddenly declare SQLException, that caller's compile-time assumptions would no longer hold. Narrowing the checked exception or declaring none is allowed. Unchecked exceptions are not subject to this checked-exception restriction.

## 3. Stack unwinding and handler selection

```mermaid
flowchart TD
 A[HTTP boundary] --> B[Wallet service]
 B --> C[Repository]
 C --> D[Driver throws IOException]
 D -->|no handler| C
 C -->|translate with cause| B
 B -->|no handler| A
 A --> E[Safe error response]
```

When a throw occurs, Java searches for a compatible handler in the active execution context. If none is available in the current method, the invocation completes abruptly and the search continues in its caller. Cleanup associated with exited scopes executes according to the language rules. The original sequence does not resume after the throw. If no handler is found, the thread terminates through its uncaught-exception handling mechanism; other threads may remain alive.

A stack trace is a diagnostic representation of execution frames, usually captured when the throwable is constructed. It is not necessarily the exact current stack at the later throw site if an existing exception object is reused. The first application frame often identifies the immediate failure, while the cause chain can expose the lower-level origin. Read both; a wrapper saying service unavailable is not evidence that the database was down.

At the JVM level, compiled methods can carry exception-table entries describing protected bytecode ranges, handler offsets and catch types. The athrow instruction explicitly throws a reference; other instructions can fail implicitly. Inspect javap -c -v to see the exception table. The language specifies observable behavior, not the precise machine-code mechanism a JIT must use. Optimized code may use different internal paths and reconstruct frames for diagnostics.

Catch ordering matters. A handler for Exception before IOException would make the latter unreachable because every IOException is already compatible with Exception. Place specific handlers first. Multi-catch, such as IOException | SQLException, is useful when unrelated types share the same handling policy. Do not combine a superclass and its subclass in one multi-catch.

## 4. Finally and ownership of resources

A resource is something whose useful lifetime must be managed: an open file, socket, database connection, lock or similar handle. Garbage collection manages reachable Java memory, not the timely release of every external resource. A leaked connection can exhaust a small pool even when heap usage is healthy.

A finally block normally executes when control leaves its associated try/catch, including return and throw. It is not an absolute guarantee against process termination, JVM halt or a computation that never exits. A return or throw from finally can replace a pending return or exception. Avoid returning from finally; it hides the actual outcome and makes debugging difficult.

```java
static int misleading() {
    try { return 1; }
    finally { return 2; } // returns 2: deliberately bad
}
```

Try-with-resources expresses ownership directly. A resource must implement AutoCloseable; its close method is invoked when the scope exits. With multiple resources, acquisition proceeds in declaration order and cleanup proceeds in reverse order. If acquisition of a later resource fails, earlier successfully acquired resources are still closed. A null resource is not closed. Java 9 and later also allow an already declared final or effectively final resource variable.

```java
try (var reader = java.nio.file.Files.newBufferedReader(path)) {
    return reader.readLine();
}
```

If reading fails and closing fails, the read failure is primary and the close failure is available through getSuppressed(). If reading succeeds and closing fails, the close failure becomes the propagated failure. This is important for output streams, where close may flush buffered data. A successful write call alone may not mean the complete operation succeeded.

<details><summary>Trace two resources and a failed body</summary>
<p>1. Open A. 2. Open B. 3. Body throws work. 4. B.close throws close-B. 5. A.close throws close-A. 6. Caller receives work with close-B and close-A suppressed, in that order.</p>
</details>

A cause and a suppressed exception are different relationships. A cause explains why a wrapper was created; a suppressed exception records a secondary failure while another failure is being propagated. Both can exist simultaneously. Preserve them when translating exceptions.

Ownership is also an API-design question. If a method receives a stream owned by its caller, closing it without a documented ownership transfer can break subsequent operations. Prefer a clear contract: whoever acquires a resource closes it unless ownership is explicitly transferred. Locks are usually released with finally after successful acquisition, rather than assuming every resource implements AutoCloseable.

## 5. Domain exceptions and stable error boundaries

A domain exception describes a violation of a business operation's contract. For a synthetic wallet, an invalid negative debit is a caller-input failure; insufficient funds is an anticipated business outcome; a storage outage is an infrastructure failure. They require different treatment. An exception hierarchy should reflect distinctions that callers actually need rather than creating a new class for every message.

```java
class StorageFailure extends RuntimeException {
    StorageFailure(String message, Throwable cause) {
        super(message, cause);
    }
}
```

A repository may catch IOException and throw StorageFailure with the original cause. The service remains independent of the particular file or database implementation. At an HTTP boundary, malformed input might map to 400, a missing resource to 404, a conflicting state to 409 and a temporary dependency outage to 503. These are examples, not universal mappings: the API contract decides. Never map every RuntimeException to 400; a programming defect is not the client's fault.

A safe response includes a stable error code and correlation identifier, with a user-appropriate message. Detailed stack traces, SQL text, tokens, filesystem paths and customer data should not be returned to the caller. Internally, log enough sanitized context to identify the operation and failure, retaining the throwable for diagnostics. Logging and rethrowing at every layer creates repeated copies of the same incident. Prefer one meaningful boundary log, with metrics for failure classes and latency.

Do not catch Exception and return null merely to keep a service running. Null may mean absent data, failed storage or a bug, and downstream code cannot distinguish them. Optional is useful for expected absence, not for silently converting dependency failures into missing records. A typed outcome can represent anticipated decisions, while exceptions represent failures that prevent fulfilling the method contract.

## 6. State consistency, retries and cancellation

Exceptions are not transactions. If code subtracts money from one wallet and then fails before crediting another, the first mutation remains unless an explicit atomic mechanism protects it. In memory, validate all preconditions and compute the new state before mutation; for concurrent access use appropriate synchronization. Across persistent records, a database transaction can provide atomicity within its scope. Across services, the design must account for partial success, duplicate requests and uncertain outcomes.

Suppose a payment service sends a request and receives a timeout. The remote system might never have received it, or might have committed the payment but lost the response. Retrying without a stable idempotency key can charge twice. Idempotency means repeated execution of the same logical request has the intended single effect. A durable key plus atomic recording of the outcome is one possible design. A local map is not sufficient across restarts or multiple instances.

Retry only failures classified as transient, and only when the operation is safe to repeat or protected by idempotency. Use bounded attempts, a total deadline, backoff and jitter; otherwise a struggling dependency receives even more load. Invalid input and authorization failures generally should not be retried unchanged. Never classify every IOException as transient: permission errors and missing configuration can persist indefinitely.

Interruption is cooperative cancellation. Many blocking Java methods throw InterruptedException and clear the interrupt status. If a method can propagate that exception, doing so preserves the cancellation signal in its contract. If it cannot, restoring the flag with Thread.currentThread().interrupt() before returning or translating is often appropriate. Do not blindly swallow interruption and continue retrying. Later concurrency lessons will cover the exact behavior of individual APIs.

In asynchronous Java, a failure can be represented as exceptional completion of a future rather than a synchronous throw at the original caller. A try/catch surrounding the submission of an asynchronous operation cannot generally catch failures that occur later. CompletableFuture.join can report exceptional completion via CompletionException; get uses ExecutionException for task failure and can also be interrupted. In Vert.x, a failed future is part of the asynchronous result path. Handle it at the appropriate boundary, and do not block an event-loop thread waiting for it. This is a preview, not an instruction to mix blocking and nonblocking APIs.

## 7. Performance and debugging

Creating ordinary throwable objects often captures stack information, and throwing requires finding a handler and transferring control. The actual cost depends on JVM, stack depth, compilation state and workload. A try block on the successful path is not equivalent to throwing on every iteration. Avoid exceptions as a normal high-frequency branch when a clear validation or typed result is available, but do not remove useful diagnostics merely because exceptions have a reputation for being slow.

For an experiment, compare valid parsing, invalid parsing using NumberFormatException, and a correctly equivalent validation path. Ensure the same input distribution, warm up the JVM, consume results and use JMH for meaningful microbenchmarks. Do not report timings from a single cold loop as a production conclusion. Exception optimizations in HotSpot are implementation details, not Java guarantees.

Production investigation example: a service begins returning 503 and the connection pool is saturated. First inspect error-rate and latency metrics, pool active/idle/wait counts and dependency health. Trace a failing request and inspect its cause and suppressed failures. Check whether every acquired connection is closed on both success and failure, and whether retries amplify the load. A heap dump alone cannot prove a connection leak; combine evidence from pool metrics, thread dumps and code paths. Reproduce the failure with a fake resource that throws on read and close. A regression test should check both the primary error and resource cleanup.

Testing failure paths requires more than asserting that some exception occurred. Assert the intended type, the cause when translating, the absence of unwanted state mutation, and whether cleanup happened. Use deterministic fakes rather than depending on a real network outage. Avoid assertions about exact JVM-generated exception message wording unless the message is explicitly part of your own API.

## 8. Specification versus implementation recap

| Guaranteed contract | Implementation or policy choice |
|---|---|
| Checked exception analysis | JIT handler dispatch strategy |
| Compatible catch selection | Exact stack trace formatting |
| Resource close ordering | Logging and HTTP error mapping |
| Suppression in try-with-resources | Exception allocation cost |
| Abrupt completion | Retry and transaction design |

The central lesson: make failure semantics explicit at each boundary, preserve diagnostic evidence, and protect state independently of exception handling.

## Hands-on lab — 45 minutes

Compile and run the playground:

```sh
javac --release 21 FailurePlayground.java
java -ea FailurePlayground
javap -c -v FailurePlayground
```

Expected output: primary=work; suppressed=close-B,close-A; wallet=100; All checks passed (each on its own line except the two suppressed names). Inspect the exception table and the generated close calls. Spend 15 minutes tracing the example, 20 minutes on the exercises and 10 minutes testing edge cases.

Exercises: (1) make B acquisition fail and prove A closes; (2) translate IOException into StorageFailure while preserving its cause; (3) reject a negative debit and an insufficient balance without changing wallet state; (4) explain why retrying a timed-out debit is unsafe without idempotency. See the separate solutions after attempting them.

## DSA — 55 minutes: sliding windows

A sliding window represents a contiguous range of an array or string. Maintain its state while advancing endpoints instead of recomputing every candidate. Today's problems use ASCII strings for simplicity and long arithmetic for sums.

### Longest substring without repeating characters

Example abcabcbb gives 3. Brute force: start at each index and extend until a duplicate occurs, using a set; expected O(n²) time, O(min(n, alphabet)) space. Optimized: keep the last seen index of each character. When a duplicate is inside the current window, move left to one past its previous index. Never move left backward. Update the maximum length after each character. Expected O(n) time and O(min(n, alphabet)) space using a hash map.

<details><summary>Walk through abba</summary>
<p>Right 0: a, left 0, best 1. Right 1: b, left 0, best 2. Right 2: b previously at 1, left becomes 2. Right 3: a previously at 0, left stays 2, best stays 2. Moving left backward would incorrectly include duplicate b.</p>
</details>

Test empty input, all identical, all distinct, abba and repeated characters at the window boundary. Java char-based code counts UTF-16 units, not full Unicode code points; define the input contract.

### Minimum size subarray sum

For positive integers and positive target, find the shortest contiguous range whose sum reaches target; return 0 if none. Example target 7, [2,3,1,2,4,3] gives 2 for [4,3]. Brute force: for every left endpoint accumulate sums until reaching target, O(n²) time and O(1) space. Optimized: add each right value; while sum reaches target, record length and remove left value. Both pointers advance at most n times, so O(n) time and O(1) space. Positivity makes shrinking monotonic; negative numbers invalidate this reasoning. Use long to avoid int overflow. Test no solution, exact target, single element and large values.

## Interview revision — 25 minutes

<details><summary>Checked versus unchecked: when would you choose each?</summary><p>Checked exceptions make callers explicitly account for a declared failure. Unchecked exceptions avoid forcing every layer to declare failures and are common in domain/infrastructure abstractions. Choose according to caller recovery and API conventions, not severity alone.</p></details>

<details><summary>Can finally mask an exception?</summary><p>Yes. Abrupt completion of finally replaces the pending outcome. Prefer try-with-resources for owned closeable resources so secondary close failures remain suppressed rather than replacing the primary failure.</p></details>

<details><summary>Does a thrown exception roll back a payment?</summary><p>No. State changes need explicit atomicity or compensation. A remote timeout can leave the result unknown; safe retries require idempotency and bounded retry policy.</p></details>

<details><summary>How do you debug a failure hidden behind a wrapper?</summary><p>Inspect the cause chain, suppressed exceptions, correlation ID and application frames; correlate with dependency metrics. Preserve the original throwable during translation.</p></details>

## Quiz

1. Is IOException checked or unchecked?
2. If A then B are opened, which closes first?
3. If work and close both fail, where is close recorded?
4. Does a thrown exception undo a previous mutation?
5. Can an overriding method broaden a declared checked exception?
6. Why is moving the sliding-window left pointer backward incorrect?

<div data-study="quiz" data-lesson="day04"></div>

<details><summary>Markdown fallback answers</summary><p>1. Checked. 2. B. 3. Suppressed on the primary work exception. 4. No. 5. No. 6. It can reintroduce a duplicate already excluded.</p></details>

## Checklist

- [ ] Explain checked and unchecked exceptions.
- [ ] Trace unwinding and resource cleanup.
- [ ] Distinguish cause from suppression.
- [ ] Run the playground and inspect bytecode.
- [ ] Explain retry safety and interruption.
- [ ] Solve both DSA problems.
- [ ] Complete interview revision.

<div data-study="checklist" data-lesson="day04"></div>

## References

- [JLS 21, chapter 11: Exceptions](https://docs.oracle.com/javase/specs/jls/se21/html/jls-11.html)
- [JLS 21, section 14.20: try](https://docs.oracle.com/javase/specs/jls/se21/html/jls-14.html#jls-14.20)
- [Throwable API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Throwable.html)
- [JVMS 21, class file format](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-4.html)
- [Longest substring](https://leetcode.com/problems/longest-substring-without-repeating-characters/)
- [Minimum size subarray sum](https://leetcode.com/problems/minimum-size-subarray-sum/)
