# Day 6 — Explained solutions

1. Returning entries aliases internal state; clear() erases history. Return List.copyOf(entries).
2. Cast offset to long before adding limit to avoid signed int overflow; bound to size before casting back.
3. ids.removeIf(id -> id.startsWith("TEMP")); alternatively Iterator.remove immediately after next.
4. remove(1) removes index 1 (20); remove(Integer.valueOf(1)) removes the value if present.

## DSA Java methods (inside a class)
```java
static class ListNode { int val; ListNode next; ListNode(int v){val=v;} }
static ListNode reverseList(ListNode head){
 ListNode previous=null,current=head;
 while(current!=null){ListNode next=current.next;current.next=previous;previous=current;current=next;}
 return previous;
}
static boolean hasCycle(ListNode head){
 ListNode slow=head,fast=head;
 while(fast!=null&&fast.next!=null){slow=slow.next;fast=fast.next.next;if(slow==fast)return true;}
 return false;
}
```
Reversal saves the remaining suffix before changing the link. Each iteration grows the reversed prefix by one. Cycle detection uses identity rather than value; inside a cycle the relative distance changes by one each iteration, so pointers meet. Both algorithms are O(n) time, O(1) extra space.

## Quiz answers
1. Map: key-value associations.
2. Amortized O(1): occasional copies spread over appends.
3. O(n): traversal from nearer endpoint.
4. Zero: capacity is not size.
5. List.copyOf: unmodifiable snapshot.
6. Enhanced for: sequential iterator.
7. No: fail-fast is diagnostic.
8. Preserve remaining nodes.
9. Reference identity.
10. Backed view.
