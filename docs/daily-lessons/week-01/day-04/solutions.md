---
title: Day 4 — Explained solutions
---
# Day 4 solutions

## Resource initialization
Use a fake resource with a close method that increments a counter. Declare A first, then call a factory for B that throws IOException. Catch the failure outside the resource scope and assert A's close counter equals one. B never becomes an initialized resource. If A.close also throws, inspect the suppressed list.

## Translation
```java
class StorageFailure extends RuntimeException {
    StorageFailure(String message, Throwable cause) { super(message,cause); }
}
static String read(java.nio.file.Path path) {
    try { return java.nio.file.Files.readString(path); }
    catch (java.io.IOException e) { throw new StorageFailure("read failed",e); }
}
```
Assert getCause() is the original IOException. Do not log a path or raw request to the public response.

## Wallet
Validate before mutation. In FailurePlayground, debit(101) throws before subtracting; debit(-1) must do likewise. Add tests for debit(100) yielding zero and a subsequent debit(1) failing. This is single-threaded; concurrent access needs separate atomicity guarantees.

## Retry
A timeout cannot distinguish no commit from commit with lost response. Use a durable idempotency key and atomically store the outcome; bound retries and preserve the request deadline.

## DSA
The runnable playground includes both optimized algorithms. For longest substring, last stores the most recent index and left is monotonic. For minimum subarray, positive elements guarantee removing a left element reduces the sum; each index enters and leaves at most once. Brute force for either problem enumerates starts and extends right, maintaining a set or sum respectively. Compare optimized results against brute force on short randomized inputs. Include empty, duplicate, exact target, no solution and overflow tests.
