## Exercises and explained solutions
1. Count successful payments by merchant: filter(Payment::successful).collect(Collectors.groupingBy(Payment::merchant, Collectors.counting())). Downstream counting avoids storing lists.
2. Find largest successful payment: filter(Payment::successful).max(Comparator.comparingLong(Payment::cents)). Linear traversal beats sorting.
3. Partition payments: collect(Collectors.partitioningBy(Payment::successful)).
4. Duplicate IDs: groupingBy(Payment::id, counting()), then filter entries with count > 1.
5. Top K: build frequency map; offer each key to a min heap ordered by frequency; poll whenever size exceeds k. Remaining keys are top candidates.
6. Product Except Self: initialize prefix=1; for each i assign output[i]=prefix then multiply prefix by nums[i]. Traverse backwards with suffix=1, multiply output[i] by suffix then update suffix. Handles zeros without division.