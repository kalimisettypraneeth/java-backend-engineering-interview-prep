import java.util.*;
import java.util.function.*;
import java.util.stream.*;
import static java.util.Comparator.*;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.*;
public class StreamsPractice {
 record Employee(int id,String name,int salary,int dept){}
 static final List<Employee> e=List.of(new Employee(101,"RAVI",50000,1),new Employee(102,"SITA",45000,1),new Employee(103,"KIRAN",55000,1),new Employee(104,"ANIL",65000,1),new Employee(105,"PRIYA",48000,1),new Employee(106,"MANOJ",100000,2),new Employee(107,"JWALITHA",75000,2),new Employee(108,"RAKESH",60000,2),new Employee(109,"SHIVA",80000,2),new Employee(110,"ABHI",70000,2),new Employee(111,"NARESH",60000,3),new Employee(112,"JOHN",40000,3));
 static final Map<Integer,String> d=Map.of(1,"HR",2,"IT",3,"ADMIN");
 static final Comparator<Employee> bySalary=comparingInt(Employee::salary);
 static final List<Integer> nums=List.of(1,2,3,4,5,5,6,2);
 static final String sentence="java streams java practice";
 static Optional<Integer> rank(int n){if(n<1)throw new IllegalArgumentException();return e.stream().map(Employee::salary).distinct().sorted(reverseOrder()).skip(n-1L).findFirst();}
 static Map<Character,Long> freq(String s){return s.chars().mapToObj(c->(char)c).collect(groupingBy(identity(),LinkedHashMap::new,counting()));}
 static List<Integer> duplicates(){Set<Integer> seen=new HashSet<>();return nums.stream().filter(x->!seen.add(x)).distinct().toList();}
 static String lazy(){var s=e.stream().filter(x->{System.out.println(x);return true;});return "No traversal without terminal operation";}
 static String reuse(){var s=e.stream();s.count();try{s.count();return "Unexpected";}catch(IllegalStateException ex){return "Stream already consumed";}}
 static void run(int q){System.out.println("Q"+q);switch(q){case 1 -> { e.forEach(System.out::println); }
case 2 -> { System.out.println(e.stream().filter(x->x.salary()>70000).toList()); }
case 3 -> { System.out.println(e.stream().map(Employee::name).toList()); }
case 4 -> { System.out.println(e.stream().map(x->x.name().toLowerCase(Locale.ROOT)).toList()); }
case 5 -> { System.out.println(e.stream().filter(x->x.dept()==2 && x.salary()>70000).toList()); }
case 6 -> { System.out.println(e.stream().map(Employee::name).filter(x->x.startsWith("R")).toList()); }
case 7 -> { System.out.println(e.stream().map(Employee::name).filter(x->x.length()>5).toList()); }
case 8 -> { System.out.println(e.stream().filter(x->x.dept()==2).count()); }
case 9 -> { System.out.println(e.stream().map(Employee::salary).distinct().toList()); }
case 10 -> { System.out.println(e.stream().map(x->new Employee(x.id(),x.name(),x.salary()+10000,x.dept())).toList()); }
case 11 -> { System.out.println(e.stream().sorted(bySalary).toList()); }
case 12 -> { System.out.println(e.stream().sorted(bySalary.reversed()).toList()); }
case 13 -> { System.out.println(e.stream().sorted(comparing(Employee::name)).toList()); }
case 14 -> { System.out.println(e.stream().sorted(comparingInt(Employee::dept).thenComparing(bySalary.reversed())).toList()); }
case 15 -> { System.out.println(e.stream().sorted(bySalary.reversed()).limit(3).toList()); }
case 16 -> { System.out.println(e.stream().sorted(bySalary).limit(3).toList()); }
case 17 -> { System.out.println(rank(2)); }
case 18 -> { System.out.println(rank(2).map(s->e.stream().filter(x->x.salary()==s).toList()).orElse(List.of())); }
case 19 -> { System.out.println(rank(4)); }
case 20 -> { System.out.println(e.stream().sorted(comparingInt(Employee::id)).skip(5).limit(5).toList()); }
case 21 -> { System.out.println(e.stream().max(bySalary)); }
case 22 -> { System.out.println(e.stream().min(bySalary)); }
case 23 -> { System.out.println(e.stream().filter(x->x.name().startsWith("A")).findFirst()); }
case 24 -> { System.out.println(e.stream().filter(x->x.dept()==3).findAny()); }
case 25 -> { System.out.println(e.stream().filter(x->x.id()==112).findFirst().map(Employee::toString).orElse("Not found")); }
case 26 -> { System.out.println(e.stream().max(comparingInt(x->x.name().length()))); }
case 27 -> { System.out.println(e.stream().anyMatch(x->x.salary()>90000)); }
case 28 -> { System.out.println(e.stream().allMatch(x->x.salary()>30000)); }
case 29 -> { System.out.println(e.stream().noneMatch(x->x.salary()<40000)); }
case 30 -> { System.out.println(d.keySet().stream().anyMatch(id->e.stream().noneMatch(x->x.dept()==id))); }
case 31 -> { System.out.println(e.stream().mapToLong(Employee::salary).sum()); }
case 32 -> { System.out.println(e.stream().map(x->(long)x.salary()).reduce(0L,Long::sum)); }
case 33 -> { System.out.println(e.stream().mapToInt(Employee::salary).average()); }
case 34 -> { System.out.println(e.stream().mapToInt(Employee::salary).summaryStatistics()); }
case 35 -> { System.out.println(e.stream().map(Employee::salary).reduce(Integer::max)); }
case 36 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept))); }
case 37 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,counting()))); }
case 38 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,averagingInt(Employee::salary)))); }
case 39 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,summingLong(Employee::salary)))); }
case 40 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,maxBy(bySalary)))); }
case 41 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,collectingAndThen(maxBy(bySalary),Optional::orElseThrow)))); }
case 42 -> { System.out.println(e.stream().collect(toMap(Employee::dept,identity(),BinaryOperator.maxBy(bySalary)))); }
case 43 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,mapping(Employee::name,toList())))); }
case 44 -> { System.out.println(e.stream().collect(groupingBy(x->d.get(x.dept()),mapping(Employee::name,toList())))); }
case 45 -> { System.out.println(e.stream().collect(groupingBy(x->d.get(x.dept()),summingLong(Employee::salary))).entrySet().stream().max(Map.Entry.comparingByValue())); }
case 46 -> { System.out.println(e.stream().collect(groupingBy(x->d.get(x.dept()),counting())).entrySet().stream().max(Map.Entry.comparingByValue())); }
case 47 -> { System.out.println(e.stream().collect(partitioningBy(x->x.salary()>60000))); }
case 48 -> { System.out.println(e.stream().collect(groupingBy(x->x.salary()<50000?"LOW":x.salary()<=70000?"MEDIUM":"HIGH"))); }
case 49 -> { System.out.println(e.stream().sorted(bySalary.reversed()).collect(groupingBy(Employee::dept,TreeMap::new,toList()))); }
case 50 -> { System.out.println(e.stream().collect(groupingBy(Employee::dept,mapping(Employee::name,joining(", "))))); }
case 51 -> { System.out.println(e.stream().collect(toMap(Employee::id,Employee::name))); }
case 52 -> { System.out.println(e.stream().collect(toMap(Employee::dept,Employee::name,(a,b)->a))); }
case 53 -> { System.out.println(e.stream().sorted(bySalary.reversed()).collect(toMap(Employee::name,Employee::salary,(a,b)->a,LinkedHashMap::new))); }
case 54 -> { System.out.println(e.stream().map(Employee::name).collect(joining(" / ","[","]"))); }
case 55 -> { System.out.println(e.stream().map(Employee::dept).collect(toSet())); }
case 56 -> { System.out.println(e.stream().map(x->x.name()+" - "+d.get(x.dept())).toList()); }
case 57 -> { System.out.println(e.stream().filter(x->"IT".equals(d.get(x.dept()))).toList()); }
case 58 -> { System.out.println(Stream.of(List.of("RAVI","SITA"),List.of("JOHN")).flatMap(Collection::stream).toList()); }
case 59 -> { System.out.println(e.stream().flatMap(x->x.name().chars().mapToObj(c->(char)c)).distinct().sorted().toList()); }
case 60 -> { System.out.println(freq("JWALITHA")); }
case 61 -> { System.out.println(freq("JWALITHA").entrySet().stream().filter(x->x.getValue()==1).map(Map.Entry::getKey).findFirst()); }
case 62 -> { System.out.println(freq("JWALITHA").entrySet().stream().filter(x->x.getValue()>1).map(Map.Entry::getKey).findFirst()); }
case 63 -> { System.out.println(duplicates()); }
case 64 -> { System.out.println(nums.stream().collect(groupingBy(identity(),counting())).entrySet().stream().filter(x->x.getValue()>1).map(Map.Entry::getKey).sorted().toList()); }
case 65 -> { System.out.println(nums.stream().collect(partitioningBy(x->x%2==0))); }
case 66 -> { System.out.println(nums.stream().mapToInt(x->x*x).filter(x->x>20).sum()); }
case 67 -> { System.out.println(Arrays.stream(sentence.split("\\s+")).collect(groupingBy(identity(),counting()))); }
case 68 -> { System.out.println(Arrays.stream(sentence.split("\\s+")).map(x->new StringBuilder(x).reverse().toString()).collect(joining(" "))); }
case 69 -> { System.out.println(IntStream.rangeClosed(1,100).sum()); }
case 70 -> { System.out.println(Arrays.stream(new int[]{1,5,3}).boxed().toList().stream().max(Integer::compareTo)); }
case 71 -> { System.out.println(e.stream().filter(x->x.salary()>70000).peek(System.out::println).toList()); }
case 72 -> { System.out.println(lazy()); }
case 73 -> { System.out.println(e.parallelStream().mapToLong(Employee::salary).sum()); }
case 74 -> { System.out.println(e.stream().sorted(bySalary).takeWhile(x->x.salary()<60000).toList()); }
case 75 -> { System.out.println(e.stream().sorted(bySalary).dropWhile(x->x.salary()<60000).toList()); }
case 76 -> { System.out.println(e.stream().collect(teeing(minBy(bySalary),maxBy(bySalary),(a,b)->List.of(a,b)))); }
case 77 -> { System.out.println(Stream.iterate(new long[]{0,1},x->new long[]{x[1],x[0]+x[1]}).limit(10).map(x->x[0]).toList()); }
case 78 -> { System.out.println(reuse()); }
default -> throw new IllegalArgumentException("Query 1–78");}}
 public static void main(String[] args){if(args.length==0){for(int q=1;q<=78;q++)run(q);}else run(Integer.parseInt(args[0]));}
}
