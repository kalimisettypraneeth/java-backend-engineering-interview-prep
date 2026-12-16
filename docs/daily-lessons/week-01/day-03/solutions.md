# Day 3 — Exercises and explained solutions

[Return to Day 3](README.md)

## Exercises

1. Why does A😀B have length 4? The emoji uses a surrogate pair. Use codePointCount for code points. Neither necessarily counts grapheme clusters.
2. Predict equality for literals, new String and runtime concat. Identity differs for distinct objects; equal sequences compare equal with equals. Interning returns a canonical reference.
3. Diagnose a mutable map key: a class with hashCode based on an ID field is inserted; if ID changes, lookup may fail because the stored hash corresponds to the old value. Use an immutable record key; verify distinct equal keys retrieve the same value.
4. Build a delimiter-separated sequence with StringJoiner. It avoids a trailing delimiter; for real CSV use a CSV library with appropriate escaping. For performance tests, vary input sizes, use JMH warmup/forks and consume the result.
5. Implement the following algorithms yourself first.

## DSA solutions

```java
class StringAlgorithms {
    // Contract: ASCII input.
    static boolean palindrome(String s) {
        int i=0, j=s.length()-1;
        while(i<j) {
            if(!Character.isLetterOrDigit(s.charAt(i))) { i++; continue; }
            if(!Character.isLetterOrDigit(s.charAt(j))) { j--; continue; }
            if(Character.toLowerCase(s.charAt(i))!=Character.toLowerCase(s.charAt(j)))
                return false;
            i++; j--;
        }
        return true;
    }

    static String prefix(String[] words) {
        if(words.length==0) return "";
        String first = words[0];
        for(int i=0;i<first.length();i++)
            for(int j=1;j<words.length;j++)
                if(i>=words[j].length() || words[j].charAt(i)!=first.charAt(i))
                    return first.substring(0,i);
        return first;
    }
}
```

Palindrome invariant: all previously processed alphanumeric endpoints match. Every iteration consumes at least one endpoint, guaranteeing O(n) time. Prefix invariant: all examined positions match across all strings; return immediately on the first mismatch. The prefix example returns a UTF-16 prefix; adapt to code points where splitting a surrogate pair is unacceptable. For one word, return that word; for an empty array, return an empty prefix. Define null-input policies before deployment.

Test cases: "", ".,", "race a car", "A man, a plan, a canal: Panama", ["flower","flow","flight"], ["","a"], ["same"], and [].

## Quiz answers

1. Four UTF-16 units, three code points for A😀B.
2. Compact storage reduces eligible backing-array payload, not necessarily total object footprint.
3. String operations do not mutate the original; assignment changes reference.
4. Literals and compile-time constant string expressions share canonical interned references.
5. Unequal keys can collide, but equal keys must have the same hash.
6. A mutable key can become unreachable through normal map lookup after its equality/hash state changes.
7. StringBuilder is usually best for local repeated accumulation, not shared mutable use.
