import java.util.*;
public class GenericsPlayground {
 record Payment(String id,long cents) {}
 static <T> void copy(List<? extends T> src,List<? super T> dst){for(T t:src)dst.add(t);}
 static <T> Map<T,Integer> counts(List<T> xs){Map<T,Integer> m=new HashMap<>();for(T x:xs)m.merge(x,1,Integer::sum);return m;}
 public static void main(String[] args){List<Payment> p=List.of(new Payment("P1",100));List<Object> out=new ArrayList<>();copy(p,out);assert out.equals(p);assert counts(List.of("a","a","b")).get("a")==2;System.out.println("Checks passed");}
}