# Day 8 — Explained solutions

1. Ledger-only: copy ledger into a new set and removeAll(gateway). Result D; inputs unchanged.
2. Comparator.comparingLong(Payment::cents).reversed().thenComparing(Payment::id). Reversing after chaining would reverse both keys.
3. Construct a new TreeSet using the sorted range view (preserves comparator), then optionally wrap it unmodifiable. Structural changes to original no longer affect the copy.
4. BigDecimal("1.0") and BigDecimal("1.00") compare as zero but equals is false. HashSet size 2; TreeSet size 1. Normalize only according to explicit domain policy.
5. Integer.compare(a,b) instead of a-b. MAX_VALUE minus -1 wraps negative, but Integer.compare returns positive.

## DSA
Both complete methods are in SetPlayground.java. Intersection removes matched keys from the lookup set, so duplicates cannot be emitted twice. Merge copies input rows, sorts safely by start, and extends the last output interval only when overlapping. Test nested intervals, empty arrays, repeated values, and MIN/MAX endpoints.

## Assessment answers
1. **equals with consistent hashCode** — Hash routes candidates; equality distinguishes them.
2. **Insertion** — Encounter order follows insertion.
3. **Second rejected** — The tree treats them as equivalent.
4. **higher** — Higher is strict; ceiling includes equality.
5. **Overflow** — Overflow can reverse the sign.
6. **Intersection in place** — It removes elements not present in the other collection.
7. **No** — It is backed by the original set.
8. **O(log n) comparisons** — Balanced tree height is logarithmic.
9. **No** — It is local and volatile.
10. **comparingLong(...).reversed().thenComparing(...)** — Reversing before chaining leaves the ID order ascending.
