public class PrimitiveDemo {

    static void change(int number) {
        number = 500;
    }

    public static void main(String[] args) {
        int amount = 100;

        change(amount);

        System.out.println(amount);
    }
}

