# Java Streams — additional practice

Optional practice, separate from the 80 scheduled lessons. Adapted from the supplied Java Streams PDF (questions 1–78, pages 4–81). Use Java 21. Predict results before opening answers; change inputs and test empty lists, ties and duplicate keys. The original PDF is not republished.

Run `javac --release 21 StreamsPractice.java` then `java StreamsPractice` or `java StreamsPractice 17` for one query. [Java source](StreamsPractice.java).

## Session 1 — Filter and map

### Q1. Print employees

<details><summary>Reveal solution</summary>

```java
e.forEach(System.out::println);
```

</details>

### Q2. Salary above 70000

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.salary()>70000).toList();
```

</details>

### Q3. All names

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::name).toList();
```

</details>

### Q4. Lowercase names

<details><summary>Reveal solution</summary>

```java
e.stream().map(x->x.name().toLowerCase(Locale.ROOT)).toList();
```

</details>

### Q5. IT employees above 70000

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.dept()==2 && x.salary()>70000).toList();
```

</details>

### Q6. Names starting R

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::name).filter(x->x.startsWith("R")).toList();
```

</details>

### Q7. Names longer than five

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::name).filter(x->x.length()>5).toList();
```

</details>

### Q8. Count IT employees

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.dept()==2).count();
```

</details>

### Q9. Unique salaries

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::salary).distinct().toList();
```

</details>

### Q10. Raise salary by 10000 without mutation

<details><summary>Reveal solution</summary>

```java
e.stream().map(x->new Employee(x.id(),x.name(),x.salary()+10000,x.dept())).toList();
```

</details>


## Session 2 — Sorting and pagination

### Q11. Salary ascending

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary).toList();
```

</details>

### Q12. Salary descending

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary.reversed()).toList();
```

</details>

### Q13. Alphabetical names

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(comparing(Employee::name)).toList();
```

</details>

### Q14. Department ascending then salary descending

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(comparingInt(Employee::dept).thenComparing(bySalary.reversed())).toList();
```

</details>

### Q15. Top three employees

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary.reversed()).limit(3).toList();
```

</details>

### Q16. Bottom three employees

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary).limit(3).toList();
```

</details>

### Q17. Second distinct highest salary

<details><summary>Reveal solution</summary>

```java
rank(2);
```

</details>

### Q18. Employees with second highest salary

<details><summary>Reveal solution</summary>

```java
rank(2).map(s->e.stream().filter(x->x.salary()==s).toList()).orElse(List.of());
```

</details>

### Q19. Fourth distinct highest salary

<details><summary>Reveal solution</summary>

```java
rank(4);
```

</details>

### Q20. Second page of five ordered by ID

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(comparingInt(Employee::id)).skip(5).limit(5).toList();
```

</details>


## Session 3 — Search and match

### Q21. Highest paid

<details><summary>Reveal solution</summary>

```java
e.stream().max(bySalary);
```

</details>

### Q22. Lowest paid

<details><summary>Reveal solution</summary>

```java
e.stream().min(bySalary);
```

</details>

### Q23. First name starting A

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.name().startsWith("A")).findFirst();
```

</details>

### Q24. Any ADMIN employee

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.dept()==3).findAny();
```

</details>

### Q25. Find ID 112 or fallback

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.id()==112).findFirst().map(Employee::toString).orElse("Not found");
```

</details>

### Q26. Longest name

<details><summary>Reveal solution</summary>

```java
e.stream().max(comparingInt(x->x.name().length()));
```

</details>

### Q27. Any salary above 90000

<details><summary>Reveal solution</summary>

```java
e.stream().anyMatch(x->x.salary()>90000);
```

</details>

### Q28. All salaries above 30000

<details><summary>Reveal solution</summary>

```java
e.stream().allMatch(x->x.salary()>30000);
```

</details>

### Q29. No salary below 40000

<details><summary>Reveal solution</summary>

```java
e.stream().noneMatch(x->x.salary()<40000);
```

</details>

### Q30. Any empty department

<details><summary>Reveal solution</summary>

```java
d.keySet().stream().anyMatch(id->e.stream().noneMatch(x->x.dept()==id));
```

</details>


## Session 4 — Reduction

### Q31. Total salary

<details><summary>Reveal solution</summary>

```java
e.stream().mapToLong(Employee::salary).sum();
```

</details>

### Q32. Total with reduce

<details><summary>Reveal solution</summary>

```java
e.stream().map(x->(long)x.salary()).reduce(0L,Long::sum);
```

</details>

### Q33. Average salary

<details><summary>Reveal solution</summary>

```java
e.stream().mapToInt(Employee::salary).average();
```

</details>

### Q34. Summary statistics

<details><summary>Reveal solution</summary>

```java
e.stream().mapToInt(Employee::salary).summaryStatistics();
```

</details>

### Q35. Maximum using reduce

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::salary).reduce(Integer::max);
```

</details>


## Session 5 — Grouping

### Q36. Employees by department

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept));
```

</details>

### Q37. Count per department

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,counting()));
```

</details>

### Q38. Average per department

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,averagingInt(Employee::salary)));
```

</details>

### Q39. Total per department

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,summingLong(Employee::salary)));
```

</details>

### Q40. Highest per department with Optional

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,maxBy(bySalary)));
```

</details>

### Q41. Highest per department without Optional

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,collectingAndThen(maxBy(bySalary),Optional::orElseThrow)));
```

</details>

### Q42. Highest using merge

<details><summary>Reveal solution</summary>

```java
e.stream().collect(toMap(Employee::dept,identity(),BinaryOperator.maxBy(bySalary)));
```

</details>

### Q43. Names by department ID

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,mapping(Employee::name,toList())));
```

</details>

### Q44. Names by department name

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(x->d.get(x.dept()),mapping(Employee::name,toList())));
```

</details>

### Q45. Department with highest payroll

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(x->d.get(x.dept()),summingLong(Employee::salary))).entrySet().stream().max(Map.Entry.comparingByValue());
```

</details>

### Q46. Department with most employees

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(x->d.get(x.dept()),counting())).entrySet().stream().max(Map.Entry.comparingByValue());
```

</details>

### Q47. Partition above 60000

<details><summary>Reveal solution</summary>

```java
e.stream().collect(partitioningBy(x->x.salary()>60000));
```

</details>

### Q48. Salary bands below 50000, 50000 through 70000, above 70000

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(x->x.salary()<50000?"LOW":x.salary()<=70000?"MEDIUM":"HIGH"));
```

</details>

### Q49. Sorted departments and salary-descending lists

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary.reversed()).collect(groupingBy(Employee::dept,TreeMap::new,toList()));
```

</details>

### Q50. Comma-separated names by department

<details><summary>Reveal solution</summary>

```java
e.stream().collect(groupingBy(Employee::dept,mapping(Employee::name,joining(", "))));
```

</details>


## Session 6 — Maps and joins

### Q51. ID to name

<details><summary>Reveal solution</summary>

```java
e.stream().collect(toMap(Employee::id,Employee::name));
```

</details>

### Q52. Department ID to first employee name

<details><summary>Reveal solution</summary>

```java
e.stream().collect(toMap(Employee::dept,Employee::name,(a,b)->a));
```

</details>

### Q53. Name to salary in descending order

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary.reversed()).collect(toMap(Employee::name,Employee::salary,(a,b)->a,LinkedHashMap::new));
```

</details>

### Q54. Join names with separators

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::name).collect(joining(" / ","[","]"));
```

</details>

### Q55. Set of occupied departments

<details><summary>Reveal solution</summary>

```java
e.stream().map(Employee::dept).collect(toSet());
```

</details>

### Q56. Employee and department labels

<details><summary>Reveal solution</summary>

```java
e.stream().map(x->x.name()+" - "+d.get(x.dept())).toList();
```

</details>

### Q57. Employees in IT by department name

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->"IT".equals(d.get(x.dept()))).toList();
```

</details>


## Session 7 — Flattening and characters

### Q58. Flatten nested names

<details><summary>Reveal solution</summary>

```java
Stream.of(List.of("RAVI","SITA"),List.of("JOHN")).flatMap(Collection::stream).toList();
```

</details>

### Q59. Unique sorted characters across names

<details><summary>Reveal solution</summary>

```java
e.stream().flatMap(x->x.name().chars().mapToObj(c->(char)c)).distinct().sorted().toList();
```

</details>

### Q60. Character frequency

<details><summary>Reveal solution</summary>

```java
freq("JWALITHA");
```

</details>

### Q61. First nonrepeated character

<details><summary>Reveal solution</summary>

```java
freq("JWALITHA").entrySet().stream().filter(x->x.getValue()==1).map(Map.Entry::getKey).findFirst();
```

</details>

### Q62. First character with repeated frequency

<details><summary>Reveal solution</summary>

```java
freq("JWALITHA").entrySet().stream().filter(x->x.getValue()>1).map(Map.Entry::getKey).findFirst();
```

</details>


## Session 8 — Number and word exercises

### Q63. Duplicates using a set (sequential only)

<details><summary>Reveal solution</summary>

```java
duplicates();
```

</details>

### Q64. Duplicates using grouping

<details><summary>Reveal solution</summary>

```java
nums.stream().collect(groupingBy(identity(),counting())).entrySet().stream().filter(x->x.getValue()>1).map(Map.Entry::getKey).sorted().toList();
```

</details>

### Q65. Partition even and odd

<details><summary>Reveal solution</summary>

```java
nums.stream().collect(partitioningBy(x->x%2==0));
```

</details>

### Q66. Sum squares greater than 20

<details><summary>Reveal solution</summary>

```java
nums.stream().mapToInt(x->x*x).filter(x->x>20).sum();
```

</details>

### Q67. Word frequency

<details><summary>Reveal solution</summary>

```java
Arrays.stream(sentence.split("\\s+")).collect(groupingBy(identity(),counting()));
```

</details>

### Q68. Reverse each word

<details><summary>Reveal solution</summary>

```java
Arrays.stream(sentence.split("\\s+")).map(x->new StringBuilder(x).reverse().toString()).collect(joining(" "));
```

</details>

### Q69. Sum 1 through 100

<details><summary>Reveal solution</summary>

```java
IntStream.rangeClosed(1,100).sum();
```

</details>

### Q70. Box array and find max

<details><summary>Reveal solution</summary>

```java
Arrays.stream(new int[]{1,5,3}).boxed().toList().stream().max(Integer::compareTo);
```

</details>


## Session 9 — Laziness and modern streams

### Q71. Debug using peek

<details><summary>Reveal solution</summary>

```java
e.stream().filter(x->x.salary()>70000).peek(System.out::println).toList();
```

</details>

### Q72. Demonstrate lazy pipeline

<details><summary>Reveal solution</summary>

```java
lazy();
```

</details>

### Q73. Parallel salary sum

<details><summary>Reveal solution</summary>

```java
e.parallelStream().mapToLong(Employee::salary).sum();
```

</details>

### Q74. Take sorted prefix below 60000

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary).takeWhile(x->x.salary()<60000).toList();
```

</details>

### Q75. Drop sorted prefix below 60000

<details><summary>Reveal solution</summary>

```java
e.stream().sorted(bySalary).dropWhile(x->x.salary()<60000).toList();
```

</details>

### Q76. Min and max with teeing

<details><summary>Reveal solution</summary>

```java
e.stream().collect(teeing(minBy(bySalary),maxBy(bySalary),(a,b)->List.of(a,b)));
```

</details>

### Q77. First ten Fibonacci numbers

<details><summary>Reveal solution</summary>

```java
Stream.iterate(new long[]{0,1},x->new long[]{x[1],x[0]+x[1]}).limit(10).map(x->x[0]).toList();
```

</details>

### Q78. Demonstrate stream reuse failure

<details><summary>Reveal solution</summary>

```java
reuse();
```

</details>


## Theory revision (PDF pages 82–83)

1. Intermediate operations build a pipeline; terminal operations consume it.
2. `map` transforms one element; `flatMap` flattens zero or more results.
3. `findFirst` respects encounter order; `findAny` need not.
4. Short-circuiting operations can avoid full traversal.
5. Collections store data; streams describe traversal and are single-use.
6. Sorting and distinct are stateful; map and filter are stateless when their functions are stateless.
7. Parallel execution is not automatically faster; avoid shared mutable state and blocking work in shared pools.
8. Optional represents an absent result for empty streams.
9. Stream.toList is unmodifiable; Collectors.toList makes no mutability guarantee.
10. toMap requires a merge policy for duplicate keys.

## Checkpoints

Q17: 80000. Q19: 70000. Q31: 748000. Q69: 5050. Q77: [0, 1, 1, 2, 3, 5, 8, 13, 21, 34]. Map iteration order is unspecified unless explicitly selected. The set-based duplicate example is deliberately sequential; prefer grouping for a stateless pipeline. Character examples use ASCII input; Unicode supplementary characters need codePoints().
