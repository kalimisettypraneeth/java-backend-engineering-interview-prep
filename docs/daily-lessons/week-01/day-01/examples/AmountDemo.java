import java.math.BigDecimal;

public class AmountDemo {

    public static void main(String[] args) {

        double floatingTotal = 0.1 + 0.2;

        BigDecimal decimalTotal =
            new BigDecimal("0.1")
                .add(new BigDecimal("0.2"));

        System.out.println(floatingTotal);
        System.out.println(decimalTotal);

        try {
            Math.addExact(Integer.MAX_VALUE, 1);
        } catch (ArithmeticException exception) {
            System.out.println("Overflow detected");
        }
    }
}

