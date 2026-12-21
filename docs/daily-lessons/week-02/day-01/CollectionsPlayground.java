import java.util.*;
public class CollectionsPlayground {
 record Transaction(String id,long cents) {
  Transaction { Objects.requireNonNull(id); if(id.isBlank()||cents<=0) throw new IllegalArgumentException("Invalid transaction"); }
 }
 static final class TransactionHistory {
  private final List<Transaction> entries=new ArrayList<>();
  void append(Transaction t){entries.add(Objects.requireNonNull(t));}
  List<Transaction> snapshot(){return List.copyOf(entries);}
  List<Transaction> page(int offset,int limit){
   if(offset<0||limit<=0) throw new IllegalArgumentException("Invalid pagination");
   if(offset>=entries.size()) return List.of();
   int end=(int)Math.min((long)offset+limit,entries.size());
   return List.copyOf(entries.subList(offset,end));
  }
  long total(){long sum=0;for(Transaction t:entries)sum=Math.addExact(sum,t.cents());return sum;}
 }
 static long sum(List<Integer> values){long total=0;for(int v:values)total+=v;return total;}
 static void expectThrows(Class<? extends RuntimeException> type,Runnable action){
  try{action.run();}catch(RuntimeException e){if(type.isInstance(e))return;throw e;}throw new AssertionError("Expected "+type.getSimpleName());
 }
 public static void main(String[] args){
  TransactionHistory h=new TransactionHistory();
  h.append(new Transaction("TX-101",2500));h.append(new Transaction("TX-102",1500));h.append(new Transaction("TX-103",1000));
  var page=h.page(0,2);var snapshot=h.snapshot();assert page.size()==2;assert h.total()==5000;
  h.append(new Transaction("TX-104",500));assert snapshot.size()==3;assert h.snapshot().size()==4;assert h.total()==5500;assert h.page(100,2).isEmpty();
  expectThrows(UnsupportedOperationException.class,snapshot::clear);expectThrows(IllegalArgumentException.class,()->h.page(-1,2));
  assert sum(new ArrayList<>(List.of(1,2,3)))==6;assert sum(new LinkedList<>(List.of(1,2,3)))==6;
  System.out.println("Page: "+page);System.out.println("Snapshot size: "+snapshot.size());System.out.println("Current size: "+h.snapshot().size());System.out.println("Total cents: "+h.total());System.out.println("All checks passed");
 }
}
