# Day 1 solutions

MemoryDemo prints 150: the copied reference initially points to the same account, then only the local parameter is reassigned.

```java
import java.util.*;
class Solutions {
    static int[] twoSum(int[] nums, int target) {
        Map<Long,Integer> seen = new HashMap<>();
        for (int i=0;i<nums.length;i++) {
            long need = (long)target - nums[i];
            if (seen.containsKey(need)) return new int[]{seen.get(need),i};
            seen.put((long)nums[i],i);
        }
        throw new IllegalArgumentException("No solution");
    }
    static boolean containsDuplicate(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int n : nums) if (!seen.add(n)) return true;
        return false;
    }
}
```
Both use expected O(n) time and O(n) space. Test repeated values, negative numbers, empty arrays (duplicate detection), and integer overflow boundaries. Two Sum assumes a valid pair or throws explicitly.
