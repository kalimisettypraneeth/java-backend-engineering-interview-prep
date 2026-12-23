import java.util.*;
import java.math.BigDecimal;
public class SetPlayground {
 record Payment(String id,long cents) {
  Payment { Objects.requireNonNull(id); if(id.isBlank()||cents<=0)throw new IllegalArgumentException(); }
 }
 static final Comparator<Payment> ORDER=Comparator.comparingLong(Payment::cents).thenComparing(Payment::id);
 static Set<String> common(Set<String> a,Set<String> b){var r=new LinkedHashSet<>(a);r.retainAll(b);return r;}
 static Set<String> difference(Set<String> a,Set<String> b){var r=new LinkedHashSet<>(a);r.removeAll(b);return r;}
 static int[] intersection(int[] a,int[] b){
  if(a.length>b.length)return intersection(b,a);
  Set<Integer> seen=new HashSet<>();for(int x:a)seen.add(x);
  int[] out=new int[a.length];int n=0;for(int x:b)if(seen.remove(x))out[n++]=x;
  return Arrays.copyOf(out,n);
 }
 static int[][] merge(int[][] input){
  int[][] a=Arrays.stream(input).map(int[]::clone).toArray(int[][]::new);
  for(int[] r:a)if(r.length!=2||r[0]>r[1])throw new IllegalArgumentException();
  Arrays.sort(a,Comparator.comparingInt(r->r[0]));
  List<int[]> out=new ArrayList<>();
  for(int[] r:a){if(out.isEmpty()||r[0]>out.get(out.size()-1)[1])out.add(r);
   else {int[] last=out.get(out.size()-1);last[1]=Math.max(last[1],r[1]);}}
  return out.toArray(int[][]::new);
 }
 public static void main(String[] args){
  var gateway=new LinkedHashSet<>(List.of("B","A","B","C"));var ledger=Set.of("B","C","D");
  assert gateway.size()==3;assert common(gateway,ledger).equals(Set.of("B","C"));
  assert difference(gateway,ledger).equals(Set.of("A"));assert gateway.size()==3;
  var collision=new HashSet<>(List.of("Aa","BB"));assert collision.size()==2;
  var p1=new Payment("P1",500);var p2=new Payment("P2",500);
  var bad=new TreeSet<>(Comparator.comparingLong(Payment::cents));bad.add(p1);assert !bad.add(p2);
  var good=new TreeSet<>(ORDER);good.add(p1);good.add(p2);assert good.size()==2;
  var amounts=new TreeSet<>(List.of(10,20,40,60));assert amounts.floor(25)==20;assert amounts.higher(20)==40;
  amounts.subSet(20,true,60,false).remove(40);assert !amounts.contains(40);
  var x=new BigDecimal("1.0");var y=new BigDecimal("1.00");assert !x.equals(y)&&x.compareTo(y)==0;
  assert Integer.compare(Integer.MAX_VALUE,-1)>0;
  assert Arrays.equals(intersection(new int[]{4,9,5},new int[]{9,4,9,8,4}),new int[]{9,4});
  assert intersection(new int[]{},new int[]{1}).length==0;
  assert Arrays.deepEquals(merge(new int[][]{{1,3},{2,6},{8,10},{10,12}}),new int[][]{{1,6},{8,12}});
  assert merge(new int[0][]).length==0;
  System.out.println("First seen: "+gateway);System.out.println("Common: "+common(gateway,ledger));
  System.out.println("Gateway only: "+difference(gateway,ledger));System.out.println("Ranked payments: "+good.size());System.out.println("All checks passed");
 }
}
