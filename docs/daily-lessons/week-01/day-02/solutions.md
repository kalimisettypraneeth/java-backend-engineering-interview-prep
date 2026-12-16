# Day 2 — Exercises and explained solutions

[Return to Day 2](README.md)

## Wallet exercises

1. Reject negative and zero deposits and debits. Validate before changing state. Boundary: debit exactly the balance leaves zero.
2. Add a fee strategy. Pass an interface to the payment operation, not an inherited wallet class. Validate the fee independently and use Math.addExact before decrementing balance to avoid wrapping.
3. Introduce an immutable transaction record with positive amount and nonblank ID validation. If it contains a list, use List.copyOf to prevent changes through aliases.
4. Expose a read-only balance accessor, not a public setter. A real wallet also needs concurrency and persistence guarantees; the demo is single-threaded.

## DSA solutions

```java
import java.util.*;
class Anagrams {
    static boolean valid(String a, String b) {
        if(a.length()!=b.length()) return false;
        int[] count = new int[26];
        for(int i=0;i<a.length();i++) {
            count[a.charAt(i)-'a']++;
            count[b.charAt(i)-'a']--;
        }
        for(int n:count) if(n!=0) return false;
        return true;
    }
    static List<List<String>> group(String[] words) {
        Map<String,List<String>> groups = new LinkedHashMap<>();
        for(String word:words) {
            int[] counts=new int[26];
            for(char c:word.toCharArray()) counts[c-'a']++;
            String key=Arrays.toString(counts);
            groups.computeIfAbsent(key,k->new ArrayList<>()).add(word);
        }
        return new ArrayList<>(groups.values());
    }
}
```

The signature is collision-free for a fixed count vector; a Java hash collision does not imply key equality. For general Unicode, define code point normalization and use a map or sorted code-point sequence. Test empty strings, repeated letters, unequal lengths, duplicate words and distinct permutations.

## Quiz answers

1. Aliasing: two references can denote one object; reassigning one does not reassign the other.
2. Initialization: superclass construction precedes subclass initializers and constructor body.
3. Composition: has-a relationship, delegates to independently replaceable policy.
4. Dispatch: overloaded signature chosen from compile-time types, override chosen from runtime receiver.
5. Records: final component references do not freeze mutable referenced objects.
6. Encapsulation: controlled operations preserve invariants; private fields do not imply thread safety.
