# Day 9 — Generics and type safety

Assigned, not confirmed completed. Java 21. 180 minutes: 55 reading, 45 coding, 55 DSA, 25 revision.

## Type safety and invariance
Generics express relationships between types at compile time. A List<String> accepts strings and returns strings without a caller cast. List<Integer> is not a subtype of List<Number>: otherwise a caller could insert a Double into an integer list. Arrays differ: they are covariant and enforce their component type at runtime, potentially throwing ArrayStoreException.

## Wildcards and bounds
A List<? extends Number> represents a list of some unknown subtype of Number. Reading as Number is safe; inserting a non-null Number is not. A List<? super Integer> accepts Integer but reads as Object because its actual element type might be Object. PECS means producer extends, consumer super. A named type parameter connects multiple positions, unlike independent wildcards. The copy method in the lab uses both bounds to transfer values safely. A bound such as <T extends Comparable<? super T>> permits comparison against T or its supertypes.

## Erasure and runtime
The compiler erases an unbounded type variable to Object and a bounded variable to its leftmost bound, inserts casts where necessary, and may generate bridge methods to preserve polymorphism. Generic declaration signatures may remain in class metadata; an ordinary ArrayList<String> does not carry its element type as a distinct runtime class. Inspect with javap -c -p -v GenericsPlayground. You cannot instantiate new T() or create new T[] directly; use a Supplier<T> or an explicit array factory. Raw types bypass checks and can cause heap pollution, where a parameterized reference refers to incompatible contents. Avoid unchecked casts at API boundaries and validate deserialized input.

## Backend design
A repository interface Repository<T,ID> can tie entity and identifier types together, preventing accidental cross-domain calls. Avoid generic abstractions that hide business invariants: a payment repository still needs idempotency and transaction semantics. Generic types do not validate JSON payloads at runtime; frameworks may use reflective type tokens to retain nested type information.

## DSA (55 minutes)
Two Sum: brute force checks every pair O(n²); a hash map of previously seen values finds complements in expected O(n) time and O(n) space. Check duplicates and avoid reusing an index. Group Anagrams: compare sorted signatures for every pair as a baseline; group by sorted string keys in O(n k log k) time for n words of length k. A 26-count signature reduces this to O(nk) for lowercase English input; do not assume that alphabet for arbitrary Unicode.

## Interview revision (25 minutes)
Explain invariance, PECS, erasure, bridge methods, raw types and why generic type safety is not runtime input validation.

## Lab (45 minutes)
[Java source](GenericsPlayground.java)

```java
import java.util.*;
public class GenericsPlayground {
 record Payment(String id,long cents) {}
 static <T> void copy(List<? extends T> src,List<? super T> dst){for(T t:src)dst.add(t);}
 static <T> Map<T,Integer> counts(List<T> xs){Map<T,Integer> m=new HashMap<>();for(T x:xs)m.merge(x,1,Integer::sum);return m;}
 public static void main(String[] args){List<Payment> p=List.of(new Payment("P1",100));List<Object> out=new ArrayList<>();copy(p,out);assert out.equals(p);assert counts(List.of("a","a","b")).get("a")==2;System.out.println("Checks passed");}
}
```

Run `javac --release 21 GenericsPlayground.java` and `java -ea GenericsPlayground`. Expected final line: Checks passed. Not execution verified.

[Exercises and solutions](solutions.md)

## Quiz
Is List<Integer> a subtype of List<Number>?

<details><summary>Reveal answer</summary>No — Invariance prevents unsafe writes.</details>

Which bound produces Number values?

<details><summary>Reveal answer</summary>? extends Number — An upper bound permits reading as Number.</details>

What is unbounded T erased to?

<details><summary>Reveal answer</summary>Object — Unbounded type variables erase to Object.</details>

Can raw types cause heap pollution?

<details><summary>Reveal answer</summary>Yes — Unchecked operations bypass generic checks.</details>

Which bound consumes Integer?

<details><summary>Reveal answer</summary>? super Integer — A lower bound permits Integer insertion.</details>

## Checklist
- [ ] Read core concepts (55 min)
- [ ] Compile and run lab (45 min)
- [ ] Complete both DSA problems (55 min)
- [ ] Review interview questions and quiz (25 min)

## References
- [Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/)
- [Java language specification](https://docs.oracle.com/javase/specs/jls/se21/html/index.html)
