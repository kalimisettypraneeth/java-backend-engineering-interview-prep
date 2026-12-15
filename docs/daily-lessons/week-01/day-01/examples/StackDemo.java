public class StackDemo {

    public static void main(String[] args) {
        int result = calculate(100);
        System.out.println(result);
    }

    static int calculate(int amount) {
        return addFee(amount, 20);
    }

    static int addFee(int amount, int fee) {
        return amount + fee;
    }
}

