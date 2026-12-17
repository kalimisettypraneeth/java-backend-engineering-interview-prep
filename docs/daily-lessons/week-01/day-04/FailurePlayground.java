import java.io.IOException;
import java.util.HashMap;
public class FailurePlayground {
    record Resource(String name) implements AutoCloseable {
        public void close() throws IOException { throw new IOException("close-" + name); }
    }
    static final class Wallet {
        private long balance = 100;
        void debit(long amount) {
            if (amount <= 0 || amount > balance) throw new IllegalArgumentException("invalid debit");
            balance -= amount;
        }
    }
    static int longest(String s) {
        var last = new HashMap<Character,Integer>();
        int left=0,best=0;
        for(int right=0;right<s.length();right++){
            Integer old=last.put(s.charAt(right),right);
            if(old!=null) left=Math.max(left,old+1);
            best=Math.max(best,right-left+1);
        }
        return best;
    }
    static int minWindow(long target,int[] a){
        if(target<=0) throw new IllegalArgumentException("positive target required");
        int left=0,best=Integer.MAX_VALUE; long sum=0;
        for(int right=0;right<a.length;right++){
            if(a[right]<=0) throw new IllegalArgumentException("positive elements required");
            sum+=a[right];
            while(sum>=target){best=Math.min(best,right-left+1);sum-=a[left++];}
        }
        return best==Integer.MAX_VALUE?0:best;
    }
    public static void main(String[] args){
        try(var a=new Resource("A");var b=new Resource("B")){
            throw new IOException("work");
        }catch(IOException e){
            assert e.getMessage().equals("work");
            assert e.getSuppressed().length==2;
            assert e.getSuppressed()[0].getMessage().equals("close-B");
            assert e.getSuppressed()[1].getMessage().equals("close-A");
            System.out.println("primary="+e.getMessage());
            System.out.println("suppressed="+e.getSuppressed()[0].getMessage()+","+e.getSuppressed()[1].getMessage());
        }
        var w=new Wallet();
        try{w.debit(101);throw new AssertionError("expected rejection");}
        catch(IllegalArgumentException expected){assert w.balance==100;}
        System.out.println("wallet="+w.balance);
        assert longest("abba")==2 && longest("")==0 && longest("abcabcbb")==3;
        assert minWindow(7,new int[]{2,3,1,2,4,3})==2;
        assert minWindow(9,new int[]{1,2})==0;
        assert minWindow(4_000_000_000L,new int[]{2_000_000_000,2_000_000_000})==2;
        System.out.println("All checks passed");
    }
}
