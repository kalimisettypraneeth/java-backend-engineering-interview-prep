public class InitializationDemo {

    static int amount = 100;

    static {
        System.out.println("Class initialized");
        amount += 50;
    }

    public static void main(String[] args) {
        System.out.println(amount);
    }
}

