import java.util.*;
public class WalletAssessment {
 record DebitRequest(String id,long cents) {
  DebitRequest { Objects.requireNonNull(id); if(id.isBlank()||cents<=0) throw new IllegalArgumentException(); }
 }
 enum Status { APPROVED, DECLINED }
 record Receipt(String id,Status status,long balanceAfter){}
 record Processed(DebitRequest request,Receipt receipt){}
 static final class Wallet {
  private long balance;
  private final Map<String,Processed> history=new HashMap<>();
  Wallet(long opening){if(opening<0)throw new IllegalArgumentException();balance=opening;}
  long balance(){return balance;}
  void credit(long cents){if(cents<=0)throw new IllegalArgumentException();balance=Math.addExact(balance,cents);}
  Receipt debit(DebitRequest r){
   Objects.requireNonNull(r); Processed old=history.get(r.id());
   if(old!=null){if(!old.request().equals(r))throw new IllegalArgumentException("Key conflict");return old.receipt();}
   Status status=Status.DECLINED;
   if(r.cents()<=balance){balance-=r.cents();status=Status.APPROVED;}
   Receipt receipt=new Receipt(r.id(),status,balance);history.put(r.id(),new Processed(r,receipt));return receipt;
  }
 }
 static long subarraySum(int[] nums,int k){
  Map<Long,Long> f=new HashMap<>();f.put(0L,1L);long p=0,count=0;
  for(int n:nums){p+=n;count+=f.getOrDefault(p-k,0L);f.merge(p,1L,Long::sum);}return count;
 }
 static int[] productExceptSelf(int[] nums){
  int[] out=new int[nums.length];int left=1,right=1;
  for(int i=0;i<nums.length;i++){out[i]=left;left*=nums[i];}
  for(int i=nums.length-1;i>=0;i--){out[i]*=right;right*=nums[i];}return out;
 }
 static void expectThrows(Class<? extends Throwable> type,Runnable r){
  try{r.run();}catch(Throwable t){if(type.isInstance(t))return;throw new AssertionError(t);}throw new AssertionError("Expected "+type);
 }
 public static void main(String[] args){
  Wallet w=new Wallet(10000);DebitRequest r=new DebitRequest("TX-101",2500);
  Receipt first=w.debit(r);assert first.equals(w.debit(r));assert w.balance()==7500;
  Receipt declined=w.debit(new DebitRequest("TX-102",8000));assert declined.status()==Status.DECLINED;
  expectThrows(IllegalArgumentException.class,()->w.debit(new DebitRequest("TX-101",100)));
  expectThrows(IllegalArgumentException.class,()->w.credit(-100));
  expectThrows(ArithmeticException.class,()->new Wallet(Long.MAX_VALUE).credit(1));
  assert subarraySum(new int[]{1,2,1,2,1},3)==4;
  assert Arrays.equals(productExceptSelf(new int[]{1,2,3,4}),new int[]{24,12,8,6});
  System.out.println(first);System.out.println(declined);System.out.println("Balance: "+w.balance());System.out.println("All checks passed");
 }
}
