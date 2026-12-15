class Account {
    int balance = 100;
}

public class ReferenceDemo {

    static void change(Account account) {
        account.balance = 500;
    }

    public static void main(String[] args) {
        Account original = new Account();

        change(original);

        System.out.println(original.balance);
    }
}

