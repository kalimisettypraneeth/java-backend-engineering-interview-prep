import java.util.HashMap;
import java.nio.charset.StandardCharsets;

public class StringPlayground {
    record PaymentKey(String merchant, String id) {}
    public static void main(String[] args) {
        String unicode = "A😀B";
        assert unicode.length() == 4;
        assert unicode.codePointCount(0, unicode.length()) == 3;
        assert "é".getBytes(StandardCharsets.UTF_8).length == 2;
        System.out.println("UTF-16 units=" + unicode.length()
            + ", code points=" + unicode.codePointCount(0, unicode.length()));

        String a = "Java", b = "Ja" + "va", c = new String("Java");
        assert a == b && a != c && a.equals(c) && a == c.intern();
        System.out.println("literal identity=" + (a == b) + ", new identity=" + (a == c));
        String alias = a;
        a = a.concat(" 21");
        assert alias.equals("Java") && a.equals("Java 21");

        assert "Aa".hashCode() == "BB".hashCode();
        assert !"Aa".equals("BB");
        System.out.println("hash collision: " + "Aa".hashCode());

        var map = new HashMap<PaymentKey, String>();
        map.put(new PaymentKey("M1", "T1"), "approved");
        assert "approved".equals(map.get(new PaymentKey("M1", "T1")));

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) builder.append(',');
            builder.append(i);
        }
        assert builder.toString().equals("0,1,2");
        System.out.println("All checks passed");
    }
}
