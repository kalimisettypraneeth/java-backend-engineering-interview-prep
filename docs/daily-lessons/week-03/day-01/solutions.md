# Day 11 solutions

A failing initializer can be demonstrated with `static class Broken { static int x = fail(); static int fail(){throw new IllegalStateException("synthetic");} }`. Access Broken.x twice in separate try/catch blocks catching LinkageError. First access wraps the runtime exception; second access sees the erroneous class. Replacing the constant with a method call makes it nonconstant, so Parent and Child initialize before 42 prints.

```java
static boolean valid(String s) {
    java.util.Deque<Character> stack = new java.util.ArrayDeque<>();
    for(char c:s.toCharArray()) {
        switch(c) {
            case '(','[','{' -> stack.push(c);
            case ')',']','}' -> {
                char expected = c==')'?'(':c==']'?'[':'{';
                if(stack.isEmpty() || stack.pop()!=expected) return false;
            }
            default -> { return false; }
        }
    }
    return stack.isEmpty();
}
static int search(int[] a,int target) {
    int lo=0,hi=a.length-1;
    while(lo<=hi){int mid=lo+(hi-lo)/2;
        if(a[mid]==target)return mid;
        if(a[mid]<target)lo=mid+1;else hi=mid-1;
    }
    return -1;
}
```
The stack rejects mismatched nesting immediately. Binary search shrinks the candidate interval on every iteration.

1. **No** — A constant variable can be embedded in the caller bytecode.

2. **Name and defining loader** — Different defining loaders can create distinct types with the same name.

3. **Bytecode structural and type safety** — Verification is not a business logic test.

4. **Lazily when needed** — The JVM permits deferred resolution.

5. **NoClassDefFoundError** — The class is marked erroneous.

6. **No** — HotSpot uses native Metaspace for much class metadata.