public class MemoryDemo {
    static class Account { int balance = 100; }
    static void change(Account a) {
        a.balance += 50;
        a = new Account();
        a.balance = 999;
    }
    public static void main(String[] args) {
        Account account = new Account();
        change(account);
        if (account.balance != 150) throw new AssertionError();
        System.out.println(account.balance);
    }
}

