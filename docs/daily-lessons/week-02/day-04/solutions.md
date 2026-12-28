## Exercises and explained solutions
1. Copy List<Integer> into List<Number>: use copy from the lab; the source produces Integer and destination consumes it.
2. Implement a generic frequency map: counts in the lab uses merge to increment existing values.
3. Explain why List<?> cannot accept a String: the unknown element type could be Integer.
4. Two Sum: scan indices i; if map contains target - nums[i], return its stored index and i; otherwise store nums[i] and i. Check complement before insertion.
5. Group Anagrams: sort each word's char array, convert to String, then use computeIfAbsent(key,k -> new ArrayList<>()).add(word).