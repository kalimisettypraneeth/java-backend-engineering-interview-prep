---
title: 'Day 2 — Object-Oriented Programming in Java'
---

# Day 2 of 80 — Object-Oriented Programming in Java

Tuesday, December 15, 2026 | Week 1 | Java 21 | 180 minutes

This lesson builds on Day 1's execution and memory model. We will translate business rules into objects without confusing the Java features with design goals.

| Activity | Minutes |
|---|---:|
| Core reading | 55 |
| Wallet implementation and experiments | 45 |
| DSA: Valid Anagram and Group Anagrams | 55 |
| Interview revision and assessment | 25 |

[Runnable WalletDemo.java](WalletDemo.java) · [Exercises and explained solutions](solutions.md)

## Chapter 1 — Classes, objects and references

A class defines a type: a set of members and constraints on operations. An object is an instance created at runtime. A variable with a class type stores a reference, not the object itself. A declaration such as `Wallet w;` does not create a Wallet. The expression `new Wallet("W1", 1000)` creates an instance and invokes its constructor; assignment places the resulting reference in the variable.

An instance field belongs to an individual object; a static field belongs to a loaded class. Instance methods receive the current object implicitly as `this`. A static method has no current instance. Two variables can point to one object, so modifications through one alias become observable through the other.

```java
Wallet first = new Wallet("W1", 1000);
Wallet alias = first;
alias.credit(200);
System.out.println(first.balance()); // 1200
```

```mermaid
flowchart LR
  first --> W["Wallet W1: balance 1200"]
  alias --> W
  other --> X["Wallet W2: balance 1000"]
```

The arrows represent references, not physical memory addresses. Distinct objects can hold identical field values. Fields receive default initialization, but local variables must be definitely assigned before use. The JVM specification defines object and reference semantics; actual layout, headers, and allocation optimizations are implementation details.

A service object typically owns behavior while a value object represents a value. For example, a wallet entity has identity and mutable balance; a currency amount should be a value. Avoid creating an all-purpose class overloaded with persistence, HTTP, authorization, and business rules. Separating responsibility permits testing in isolation.

## Chapter 2 — Constructors and initialization

Constructors establish valid initial state. They have the class name and no return type. A compiler-provided default constructor exists only when no constructor is declared. Constructor overloading allows several ways to construct a valid object, but avoid duplicate initialization logic.

```java
class Account {
    private final String id;
    private long cents;
    Account(String id) { this(id, 0); }
    Account(String id, long cents) {
        if (id == null || id.isBlank() || cents < 0) {
            throw new IllegalArgumentException("Invalid account");
        }
        this.id = id;
        this.cents = cents;
    }
}
```

In Java 21, an explicit `this(...)` or `super(...)` constructor invocation is the first statement in that constructor. Initialization first allocates the object and assigns default values. The superclass constructor chain runs; for each class, instance initializers and instance field initializers execute in declaration order before the remainder of that class constructor. Static initialization is distinct and occurs when the class is initialized.

<div data-study="constructor-order"></div>

Never publish `this` from a constructor to a shared registry or another thread; another observer may encounter partially initialized state. Likewise, calling an overridable method in a superclass constructor can dynamically dispatch to a subclass whose fields are not initialized.

For example, a base constructor calls `describe()` while a derived class initializes `name = "wallet"`. The derived implementation can see null before its field initializer runs. Use private/final helpers in constructors; factories are helpful when construction is complex, named, or requires selecting implementations.

## Chapter 3 — Encapsulation and invariants

Encapsulation is about controlling access to representation so every operation preserves the type's invariant. Merely adding getters and setters is not sufficient. A wallet should never expose a setter that allows negative balances. Instead provide meaningful operations such as deposit and withdraw, validating amounts and checking available funds.

```java
void debit(long amount) {
    if (amount <= 0 || amount > balance) {
        throw new IllegalArgumentException("Invalid debit");
    }
    balance -= amount;
}
```

Private members are accessible within the enclosing top-level class's nest. Package access allows other classes in the same package. Protected access includes package access and restricted access from subclasses in other packages. Public is widest, subject to class/module accessibility. Narrow visibility reduces the number of clients that can depend on implementation details.

Defensive copying protects invariants when receiving or returning mutable structures. `List.copyOf(input)` creates an unmodifiable list snapshot of its elements (not a deep copy). Returning an unmodifiable view of a mutable backing list still permits changes through another alias.

Encapsulation is not thread safety: simultaneous debits can race on a shared mutable wallet. A production payment system needs transaction boundaries, idempotency and concurrency control. Never use binary floating point for exact decimal accounting; minor units with checked arithmetic or BigDecimal with explicit rounding are common designs.

## Chapter 4 — Inheritance and composition

Inheritance expresses an is-a relationship. Every subtype should satisfy the behavioral expectations of its base type. Java permits one direct superclass and multiple interfaces. A subclass inherits eligible members, but constructors are not inherited; private members are not directly accessible. An inherited method can still read superclass private state.

An is-a relationship in English is insufficient: a Square that inherits Rectangle setters may break client's expectation that width and height can change independently. The Liskov substitution principle asks whether callers written for the base type still behave correctly with its subtype.

Composition expresses has-a. A wallet service can hold a FeePolicy rather than inherit from FeePolicy. Dependencies become replaceable without extending the inheritance hierarchy.

```java
interface FeePolicy { long fee(long cents); }
final class Checkout {
    private final FeePolicy fees;
    Checkout(FeePolicy fees) { this.fees = fees; }
    long total(long cents) { return Math.addExact(cents, fees.fee(cents)); }
}
```

```mermaid
flowchart LR
  Checkout -->|has a| FeePolicy
  FlatFee -->|implements| FeePolicy
  NoFee -->|implements| FeePolicy
```

Composition is useful for behavior that varies independently, such as fees, retry strategies and storage. Inheritance remains appropriate for stable contracts and well-designed framework extension points. Deep hierarchies couple subclasses to base-class changes and can make debugging difficult.

## Chapter 5 — Polymorphism and dispatch

A reference declared as an interface or superclass can point to different concrete implementations. The compiler checks whether a method is available on the declared type; normal instance method invocation selects the implementation based on the runtime receiver.

```java
interface Notifier { void send(String message); }
class ConsoleNotifier implements Notifier {
    public void send(String message) { System.out.println(message); }
}
Notifier n = new ConsoleNotifier();
n.send("Paid");
```

The declared type controls which members are accessible. The object type controls overridden instance-method dispatch. The JVM typically uses invokevirtual or invokeinterface bytecode for such calls; exact JIT implementation strategies are not specified. HotSpot may devirtualize or inline a call when justified, retaining correct Java semantics.

<div data-study="dispatch"></div>

Fields are not dynamically dispatched. Static methods are hidden, not overridden. Private methods cannot be overridden by subclasses; final methods cannot be overridden. Casting a reference changes its compile-time type, not the object's identity. An invalid downcast throws ClassCastException. Pattern matching with instanceof can safely bind a reference after the type check.

## Chapter 6 — Overloading versus overriding

| Feature | Overloading | Overriding |
|---|---|---|
| Meaning | Same name, different parameter signatures | Subclass implementation of inherited instance method |
| Selection | Compile time | Runtime receiver after signature selection |
| Return type alone | Cannot distinguish overloads | Covariant reference return allowed |
| Access | Independent | Cannot reduce accessibility |

```java
static void show(Object x) { System.out.println("Object"); }
static void show(String x) { System.out.println("String"); }
Object value = "Java";
show(value); // Object
```

The call uses the declared type even though the object is a String. Boxing, widening and varargs affect overload resolution; avoid families of overloads that make null or numeric calls ambiguous. Override with @Override so the compiler catches accidental signature changes. An overriding method may not broaden checked exceptions beyond its inherited contract. Dynamic dispatch occurs only after the compiler resolves the applicable method signature.

## Chapter 7 — Interfaces and abstract classes

An interface represents a contract clients can depend upon. It may declare abstract methods, constants, default methods, static methods and private helper methods. Interface fields are implicitly public static final. Implementing classes can implement many interfaces. A functional interface has one abstract method (subject to Object-method rules), enabling lambdas such as `amount -> 0`.

An abstract class can define instance state, constructors and partial implementation. It cannot itself be instantiated; a concrete subclass implements remaining abstract methods. Prefer interfaces at boundaries to make testing and substitution easier; use an abstract class when implementations genuinely share state and lifecycle.

If two unrelated interfaces provide conflicting default implementations, the class must resolve the conflict. An applicable class implementation takes priority over interface defaults. Do not use defaults to silently impose unsupported business behavior.

## Chapter 8 — Immutability, records and sealed types

An immutable object's observable state cannot change after construction. A final reference is not an immutable object: `final List<String> names = new ArrayList<>();` prevents reassigning names but permits adding elements. A reliable immutable type validates input, stores private final state, avoids leaking mutable references and provides value-returning transformations.

Records generate component accessors, a canonical constructor, equals, hashCode and toString based on components. Records are implicitly final, but their contents are only shallowly immutable; defensive copies still matter.

```java
record Purchase(String id, java.util.List<String> items) {
    Purchase {
        if (id == null || id.isBlank()) throw new IllegalArgumentException();
        items = java.util.List.copyOf(items);
    }
}
```

Sealed types restrict permitted direct subtypes. Each permitted subtype must be final, sealed or non-sealed (records are implicitly final). With Java 21 pattern switch and an exhaustive hierarchy, callers can handle known alternatives without a catch-all masking newly introduced cases.

```java
sealed interface Result permits Approved, Rejected {}
record Approved(String id) implements Result {}
record Rejected(String reason) implements Result {}
```

Use records for transparent data values and sealed hierarchies for fixed domain alternatives. Use ordinary classes for entities with mutable lifecycle or controlled identity. Immutability reduces shared-state risks but does not eliminate the need for safe publication, database concurrency control or atomic multi-object updates.

## Hands-on project — Wallet

Compile and run in the lesson directory:

```sh
javac --release 21 WalletDemo.java
java -ea WalletDemo
```

Expected output: `W1 balance: 1250 cents`, then `All checks passed`. The example deliberately models a single-threaded in-memory wallet; it is not a production payment ledger.

Trace constructor validation, reference aliasing, policy composition and invalid debit handling. Add a percentage fee policy using explicit rounding and consider overflow. Write tests for zero/negative inputs, insufficient funds, and large amounts. Do not add a balance setter.

## DSA — Valid Anagram and Group Anagrams

Assume lowercase English letters for the optimized frequency-array solution. In Valid Anagram, two strings are anagrams iff they contain equal counts of each character. Sorting both copies is O(n log n) time and O(n) copy space. Counting letters takes O(n) time and O(1) additional space for a fixed alphabet. Check lengths first, increment counts for one string and decrement for the other; all counts must be zero.

Grouping anagrams compares signatures rather than every pair. Brute force pairwise comparison costs roughly O(m²k) for m words of length k using counts. A hash map from sorted word to list takes O(m k log k) time and O(mk) output/signature space. A frequency signature improves expected time to O(mk) for fixed alphabet; use unambiguous delimiters, not concatenated digits.

Try: eat, tea, tan, ate, nat, bat. Eat, tea, ate share the same signature. Empty words share the empty signature. Unicode requires defining normalization and character units explicitly rather than indexes a–z.

[Exercises, DSA implementations and solutions](solutions.md)

## Interview revision

1. Class versus object? A class defines the type; each instance holds its own state.
2. Why prefer composition? It separates independently varying behavior and avoids inheriting incidental implementation details.
3. Is overloading polymorphic at runtime? Signature selection is compile-time; overriding of that selected instance signature is runtime.
4. Can a record contain mutable state? Its reference components are final, but the referenced objects can mutate.
5. Does private guarantee thread safety? No. Visibility and concurrent access are separate problems.
6. Why avoid invoking overridable methods in constructors? Subclass fields may not be initialized.
7. When choose an abstract class? Shared state, construction and deliberately common implementation; interfaces give more flexible contracts.

## Knowledge assessment

<div data-study="quiz" data-lesson="day02"></div>

Markdown fallback: Explain aliasing, constructor order, composition versus inheritance, dispatch, immutable records and the invalid-debit invariant before checking [answers](solutions.md#quiz-answers).

## Study checklist

<div data-study="checklist" data-lesson="day02"></div>

- [ ] Explain class, instance, reference and initialization
- [ ] Implement Wallet and verify its invariants
- [ ] Compare composition, inheritance, interfaces and abstract classes
- [ ] Trace dispatch and explain immutability, records and sealed types
- [ ] Solve both anagram problems and complete interview assessment

Completion remains learner-confirmed; browser checklists are local.

## References

- [JLS 21 §8 Classes](https://docs.oracle.com/javase/specs/jls/se21/html/jls-8.html)
- [JLS 21 §9 Interfaces](https://docs.oracle.com/javase/specs/jls/se21/html/jls-9.html)
- [JLS 21 §12.5 Creation of New Class Instances](https://docs.oracle.com/javase/specs/jls/se21/html/jls-12.html#jls-12.5)
- [JLS 21 §15.12 Method Invocation Expressions](https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.12)
- [JEP 395: Records](https://openjdk.org/jeps/395)
- [JEP 409: Sealed Classes](https://openjdk.org/jeps/409)
