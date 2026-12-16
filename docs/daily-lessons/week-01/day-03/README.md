---
title: 'Day 3 — Java Strings, Immutability and Object Equality'
---

# Day 3 of 80 — Java Strings, Immutability and Object Equality

Wednesday, December 16, 2026 | Week 1 | Java 21 | 180 minutes

Strings appear throughout backend engineering: API requests, JSON, authentication, database queries, caches, logging and transactions. Understanding their behavior prevents subtle production defects.

| Activity | Minutes |
|---|---:|
| Strings, immutability and equality | 55 |
| Java implementation and debugging | 45 |
| DSA: Two pointers and string traversal | 55 |
| Interview revision and quiz | 25 |

[Runnable StringPlayground.java](StringPlayground.java) · [Exercises and explained solutions](solutions.md)

## Chapter 1 — Understanding strings from first principles

A computer ultimately stores binary values. Text requires a convention mapping characters to numerical values and a mechanism for storing and processing sequences of those values. Java provides the String class for text. It is a reference type from java.lang, not a primitive type. String is final and its observable character sequence is immutable.

A Java char is a 16-bit UTF-16 code unit, not necessarily an entire Unicode character. Unicode code points identify characters; supplementary code points require a surrogate pair in UTF-16.

```java
String text = "A😀B";
System.out.println(text.length()); // 4
System.out.println(text.codePointCount(0, text.length())); // 3
```

```mermaid
flowchart LR
 A["A · 1 UTF-16 unit"] --> E["😀 · 2 UTF-16 units"] --> B["B · 1 UTF-16 unit"]
```

Length counts four units, while the sequence contains three code points. Even code points are not always user-perceived characters: combining marks and joined emoji sequences may form a single visual grapheme. For customer names, messaging and truncation, define what is being counted instead of assuming char equals a displayed character.

Strings represent text, while byte arrays represent binary data. An encoding maps text to bytes. UTF-8 represents é using two bytes but a single UTF-16 unit.

```java
String s = "é";
byte[] bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
System.out.println(s.length()); // 1
System.out.println(bytes.length); // 2
```

Specify encoding for protocols and files. Enforce byte-based API limits after encoding, rather than using String.length(). Decoding invalid byte sequences may replace malformed input with replacement characters by default; use a configured CharsetDecoder with REPORT when malformed data must be rejected.

## Chapter 2 — Internal implementation and compact strings

Older OpenJDK implementations used char[] storage. Each code unit used two bytes in the array even for Latin text. Java 9 introduced Compact Strings (JEP 254). In modern OpenJDK, String uses a byte[] plus an encoding discriminator (coder), and fields for caching its hash. Latin-1 contents can store one byte per code unit; other contents use UTF-16 representation.

| Text | Traditional char array payload | Compact Latin-1 payload |
|---|---:|---:|
| Java | 8 bytes | 4 bytes |
| 30 Latin-1 characters | 60 bytes | 30 bytes |
| 1 million distinct 30-character Latin-1 values | 60 MB | 30 MB |

The calculation excludes object/array headers, references, alignment, cached hash, sharing and deduplication. It is not a 50% reduction in whole object memory. Use heap analysis or Java Object Layout for actual footprint; don't assume every JVM matches OpenJDK representation.

<div data-study="compact"></div>

| Java contract | OpenJDK implementation |
|---|---|
| Observable sequence is immutable | Internal byte array and coder |
| length counts UTF-16 units | Optimized representation-aware methods |
| equals compares character sequences | Optimized comparison routines |
| hashCode follows documented formula | May cache the hash |
| Literals are interned | JVM intern table mechanics |

Operations such as substring produce a string with the requested sequence. Modern OpenJDK generally copies substring storage rather than maintaining a slice of a large array (unlike some older releases). Do not rely on allocation identity or internal field layouts: implementations can differ and JIT compilation can avoid allocations when safe.

## Chapter 3 — Immutability and reference reassignment

An immutable object's observable state does not change after construction. When you write `String updated = original.concat(" 21");`, original remains unchanged. Similarly `name.toUpperCase();` doesn't change name unless its result is assigned. String operations are free to return the same instance when equivalent; never rely on new identity.

```java
String a = "Java";
String b = a;
a = a.concat(" 21");
System.out.println(a); // Java 21
System.out.println(b); // Java
```

<div data-study="immutability"></div>

Immutability allows sharing values without mutation, supports stable hash keys, prevents hidden changes to tokens/configuration after validation, and makes string pooling practical. It does not make an entire operation atomic. Several threads writing a shared variable holding a String still need synchronization or a suitable concurrent abstraction.

For custom immutable objects, use private final fields, validate before publishing, make defensive copies of mutable inputs and return copies or immutable snapshots. A final reference prevents reassignment, not mutation of its target. Beware shallow records: a record with a List or byte[] still needs defensive copying; arrays also have identity-based equals unless you define value semantics appropriately.

## Chapter 4 — String pool and intern()

Identical string literals and string-valued compile-time constant expressions are interned according to the Java language contract. Interning provides a canonical reference for equal strings; String.intern() returns the canonical equal String.

```java
String a = "Java";
String b = "Ja" + "va";
String c = new String("Java");
String p = "Ja";
String d = p + "va";
System.out.println(a == b); // true
System.out.println(a == c); // false
System.out.println(a == d); // false
System.out.println(a.equals(d)); // true
System.out.println(a == c.intern()); // true
```

The compiler evaluates the literal concatenation at compile time. The runtime concatenation creates a result under the language rules; it is not automatically the canonical interned value. A final String initialized with a constant expression can participate in compile-time constant folding.

```mermaid
flowchart LR
 a --> Pool["canonical Java"]
 b --> Pool
 c --> Other["distinct Java object"]
 d --> Runtime["runtime Java result"]
 Other -->|intern| Pool
```

<div data-study="pool"></div>

Avoid interning every externally supplied ID: it may increase table pressure and adds work; use measurements and a bounded cache when deduplication is warranted. Interning is not a general-purpose cache or authorization mechanism. Never compare API strings with == just because a few test literals happened to work.

## Chapter 5 — Identity, equality and null

For object references, == tests identity (or both null). equals expresses logical equality according to the implementation. Object.equals defaults to identity; String overrides it to compare the character sequence. For Strings, equals is case-sensitive and does not perform Unicode normalization.

```java
String x = new String("APPROVED");
String y = "APPROVED";
System.out.println(x == y); // false
System.out.println(x.equals(y)); // true
System.out.println("APPROVED".equals(null)); // false
System.out.println(java.util.Objects.equals(null, null)); // true
```

Use Objects.equals(a,b) for null-safe general comparisons. If a missing value should be invalid, validate instead of silently treating null as ordinary content. For case conversion intended to be locale-independent (such as protocol identifiers), specify Locale.ROOT. User-facing language behavior requires appropriate localization and potentially normalization. Case-insensitive comparison is not a substitute for canonical identity rules.

The equals contract requires reflexivity, symmetry, transitivity, consistency for unchanged information, and false when compared to null. Violating symmetry across base/subclasses is a common reason to favor final value classes or deliberate identity policies. Entities (e.g., wallets) may define equality by stable business identity; values (e.g., an amount plus currency) compare meaningful components.

## Chapter 6 — hashCode, collections and stable keys

Hash-based collections first use hashCode to narrow candidate positions, then use equals to confirm a matching key. Equal objects must have equal hashes; unequal objects may collide. Do not implement equals without hashCode.

For String, the specified formula uses a polynomial over UTF-16 units with multiplier 31 and Java int arithmetic. For example, "Aa" and "BB" both hash to 2112 but are not equal. Hash codes are not secure fingerprints; use cryptographic APIs when a cryptographic digest is necessary.

```java
record PaymentKey(String merchant, String id) {}
var map = new java.util.HashMap<PaymentKey, String>();
map.put(new PaymentKey("M1","T1"), "approved");
System.out.println(map.get(new PaymentKey("M1","T1"))); // approved
```

```mermaid
flowchart TD
 K[Lookup key] --> H[Compute hash and select candidate location]
 H --> E{Equal key found?}
 E -->|yes| V[Return value]
 E -->|no| N[Not found]
```

A mutable key is dangerous when fields participating in equality/hash change after insertion. The lookup may search a different bucket, leaving an effectively lost entry even while it remains in the map. Use immutable keys, or remove and reinsert if mutation is indispensable. In modern OpenJDK HashMap can treeify certain high-collision buckets under specific conditions, but this is not a general guarantee of worst-case constant time. Expected O(1) lookup assumes sensible hashing and load.

## Chapter 7 — Concatenation and mutable builders

+ is readable for a small fixed expression. Since Java 9, javac commonly emits invokedynamic string concatenation through StringConcatFactory rather than a literal StringBuilder chain. This is an implementation strategy, not a promise that all concatenations are optimized.

Repeated concatenation in a loop can repeatedly copy the growing prefix and create temporary objects. For n short pieces, this can cost quadratic total copied characters. StringBuilder maintains a growable mutable buffer and is intended for single-threaded use. Append operations are usually amortized efficient; toString produces the final immutable String.

```java
StringBuilder b = new StringBuilder(64);
for (int i = 0; i < 3; i++) {
    if (i > 0) b.append(',');
    b.append(i);
}
System.out.println(b.toString()); // 0,1,2
```

StringBuffer synchronizes individual methods; it does not make multi-step workflows automatically atomic. Prefer a local StringBuilder when no sharing is required. String.join and StringJoiner improve readability for delimiter-based output. Use serialization libraries for structured JSON; concatenating untrusted inputs into SQL or shell commands is unsafe. Use parameters and structured APIs instead.

Large builder retention and logging can increase allocation and GC pressure. Avoid keeping an oversized builder in long-lived ThreadLocal without bounds. Compare performance via JMH with warmup and realistic inputs, not tiny loops measured once; ensure results are consumed so compiler optimizations do not invalidate measurements.

## Hands-on — String Playground

```sh
javac --release 21 StringPlayground.java
java -ea StringPlayground
javap -c -p StringPlayground
```

Observe equality results, a hash collision, immutability and code-point counts. Inspect the bytecode for concatenation. Assertions check the examples. Expected output includes `UTF-16 units=4, code points=3`, `literal identity=true, new identity=false`, `hash collision: 2112`, and `All checks passed`.

Exercise: build a stable record key for a synthetic payment cache and show that distinct equal values retrieve the same entry. Write a CSV-like delimiter exercise using StringJoiner (not a real CSV encoder); compare builder and loop concatenation with a proper benchmark design. Diagnose a deliberately broken mutable key using the solution notes.

## DSA — Valid Palindrome and Longest Common Prefix

Valid Palindrome: ignoring non-alphanumeric characters and letter case, determine whether the remaining sequence reads the same from either direction. Brute force creates a normalized copy and compares it with a reversed copy: O(n) time, O(n) space. Two pointers skip invalid characters, compare normalized endpoints, then move inward: O(n) time, O(1) space for ASCII input.

Example: "A man, a plan, a canal: Panama" normalizes to "amanaplanacanalpanama". Compare a/a, m/m, a/a and continue until pointers cross. Empty or punctuation-only input is true. For full Unicode, the char-based method is insufficient; define normalization and use code-point traversal.

Longest Common Prefix: start from the first word and compare each character position across all words. Stop on mismatch or end of any word. For m words and min length k, O(mk) time and O(k) for the returned String (auxiliary space O(1) excluding output). Another approach progressively shrinks a prefix; naive repeated substring/copy can add allocations. Example ["flower","flow","flight"] yields "fl"; ["dog","racecar","car"] yields empty.

<div data-study="palindrome"></div>

[DSA implementations, exercises and explained solutions](solutions.md)

## Interview revision

1. What is the distinction between String.length and codePointCount? UTF-16 units versus Unicode code points.
2. Why is String immutable? Safe value sharing, stable equality/hashing and canonicalization, among other benefits.
3. Does == compare String content? No, it compares reference identity.
4. Can unequal Strings have equal hashes? Yes; Aa and BB illustrate a collision.
5. Is a final reference immutable? No; it can refer to a mutable object.
6. When choose StringBuilder? Repeated local accumulation, especially in loops. Avoid premature micro-optimization of simple concatenations.
7. How would you debug a missing HashMap entry? Check equality/hash contract, key mutation, insertion and lookup types, and concurrency.
8. Are Compact Strings a universal Java specification guarantee? No; they are an OpenJDK implementation choice.

## Knowledge assessment

<div data-study="quiz" data-lesson="day03"></div>

Markdown fallback: explain UTF-16 counts, compact storage limits, reassignment, literal pooling, hash collisions and mutable map keys, then check [answers](solutions.md#quiz-answers).

## Study checklist

<div data-study="checklist" data-lesson="day03"></div>

- [ ] Explain Unicode code points, code units and encoding
- [ ] Distinguish Java contract and OpenJDK internal representation
- [ ] Trace immutability, pool and equality examples
- [ ] Explain hash contracts and stable keys
- [ ] Run StringPlayground and inspect bytecode
- [ ] Solve both DSA problems and complete assessment

Completion remains learner-confirmed; browser checklists are local.

## References

- [Java 21 String API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html)
- [Java 21 Object API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html)
- [Java 21 StringBuilder API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/StringBuilder.html)
- [JEP 254: Compact Strings](https://openjdk.org/jeps/254)
- [JEP 280: Indify String Concatenation](https://openjdk.org/jeps/280)
- [JLS 21 §3.10.5 String Literals](https://docs.oracle.com/javase/specs/jls/se21/html/jls-3.html#jls-3.10.5)
