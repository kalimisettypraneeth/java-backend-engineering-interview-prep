import java.util.*;
import java.util.function.Function;
import java.util.stream.*;
public class StreamsPlayground {
 record Payment(String id,String merchant,long cents,boolean successful) {
 Payment {Objects.requireNonNull(id);Objects.requireNonNull(merchant);if(id.isBlank()||merchant.isBlank()||cents<=0)throw new IllegalArgumentException();}
 }
 static Map<String,Long> merchantTotals(List<Payment> p){return p.stream().filter(Payment::successful).collect(Collectors.toMap(Payment::merchant,Payment::cents,Math::addExact,TreeMap::new));}
 static Map<String,Payment> indexPayments(List<Payment> p){return p.stream().collect(Collectors.toMap(Payment::id,Function.identity(),(a,b)->{if(!a.equals(b))throw new IllegalStateException("Conflicting ID");return a;}));}
 static long total(List<Payment> p){return p.stream().filter(Payment::successful).mapToLong(Payment::cents).reduce(0L,Math::addExact);}
 public static void main(String[] args){var p=List.of(new Payment("P1","Amazon",2500,true),new Payment("P2","Costco",5000,true),new Payment("P3","Amazon",1500,true),new Payment("P4","Costco",3000,false),new Payment("P5","Target",2000,true));assert total(p)==11000;assert merchantTotals(p).equals(Map.of("Amazon",4000L,"Costco",5000L,"Target",2000L));assert indexPayments(p).size()==5;System.out.println(merchantTotals(p));System.out.println("Checks passed");}
}