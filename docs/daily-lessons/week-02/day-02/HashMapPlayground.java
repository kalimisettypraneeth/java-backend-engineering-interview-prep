import java.util.*;
public class HashMapPlayground {
 record TxKey(String wallet, String id) {
  TxKey { Objects.requireNonNull(wallet); Objects.requireNonNull(id);
   if(wallet.isBlank()||id.isBlank()) throw new IllegalArgumentException("blank key"); }
 }
 record Payment(TxKey key,long cents) {
  Payment { Objects.requireNonNull(key); if(cents<=0) throw new IllegalArgumentException("amount"); }
 }
 static final class Index {
  private final Map<TxKey,Payment> payments=new HashMap<>();
  boolean register(Payment p) {
   Objects.requireNonNull(p);
   Payment old=payments.putIfAbsent(p.key(),p);
   if(old==null)return true;
   if(!old.equals(p))throw new IllegalArgumentException("conflicting replay");
   return false;
  }
  Map<TxKey,Payment> snapshot(){return Map.copyOf(payments);}
 }
 static final class MutableKey {
  int id; MutableKey(int id){this.id=id;}
  public int hashCode(){return id;}
  public boolean equals(Object o){return o instanceof MutableKey k && id==k.id;}
 }
 static int bucket(int raw,int capacity){
  if(capacity<=0||(capacity&(capacity-1))!=0)throw new IllegalArgumentException("power of two required");
  return (raw^(raw>>>16))&(capacity-1);
 }
 static long subarraySum(int[] a,long k){
  Map<Long,Long> freq=new HashMap<>();freq.put(0L,1L);
  long prefix=0,count=0;
  for(int x:a){prefix+=x;count+=freq.getOrDefault(prefix-k,0L);freq.merge(prefix,1L,Long::sum);}
  return count;
 }
 static int longestConsecutive(int[] a){
  Set<Integer> set=new HashSet<>();for(int x:a)set.add(x);
  int best=0;
  for(int x:set){
   if(x!=Integer.MIN_VALUE&&set.contains(x-1))continue;
   int cur=x,len=1;
   while(cur!=Integer.MAX_VALUE&&set.contains(cur+1)){cur++;len++;}
   best=Math.max(best,len);
  }
  return best;
 }
 public static void main(String[] args){
  Index index=new Index();var key=new TxKey("W1","TX1");
  var p=new Payment(key,2500);
  assert index.register(p);assert !index.register(new Payment(new TxKey("W1","TX1"),2500));
  try{index.register(new Payment(key,3000));throw new AssertionError("conflict missed");}catch(IllegalArgumentException expected){}
  assert index.snapshot().size()==1;
  Map<MutableKey,String> broken=new HashMap<>();var mutable=new MutableKey(1);
  broken.put(mutable,"stored");mutable.id=2;
  assert broken.get(mutable)==null;assert broken.size()==1;
  mutable.id=1;assert "stored".equals(broken.get(mutable));
  assert "Aa".hashCode()=="BB".hashCode();
  Map<String,Integer> collisions=new HashMap<>();collisions.put("Aa",1);collisions.put("BB",2);assert collisions.size()==2;
  assert bucket(17,16)==1;assert bucket(17,32)==17;
  assert subarraySum(new int[]{1,1,1},2)==2;
  assert subarraySum(new int[]{1,-1,0},0)==3;
  assert subarraySum(new int[]{},0)==0;
  assert longestConsecutive(new int[]{100,4,200,1,3,2,2})==4;
  assert longestConsecutive(new int[]{Integer.MIN_VALUE,Integer.MAX_VALUE})==1;
  assert longestConsecutive(new int[]{})==0;
  System.out.println("Registered payments: "+index.snapshot().size());
  System.out.println("Collision keys: "+collisions.size());
  System.out.println("Hash 17: bucket "+bucket(17,16)+" -> "+bucket(17,32));
  System.out.println("All checks passed");
 }
}
