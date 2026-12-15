public class MemoryPlayground {

    static class Account {

        private long balance;

        Account(long balance) {
            this.balance = balance;
        }

        void deposit(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException(
                    "Amount must be positive"
                );
            }

            balance = Math.addExact(balance, amount);
        }

        long getBalance() {
            return balance;
        }
    }

    static void changePrimitive(int amount) {
        amount += 50;
    }

    static void changeAccount(Account account) {
        account.deposit(50);

        account = new Account(999);

        System.out.println(
            "Inside method: " + account.getBalance()
        );
    }

    public static void main(String[] args) {

        int amount = 100;

        changePrimitive(amount);

        System.out.println("Primitive: " + amount);

        Account account = new Account(100);

        changeAccount(account);

        System.out.println(
            "Original account: " + account.getBalance()
        );

        Account alias = account;

        alias.deposit(25);

        System.out.println(
            "After alias mutation: " + account.getBalance()
        );

        if (amount != 100 || account.getBalance() != 175) {
            throw new AssertionError("Unexpected result");
        }

        System.out.println("Checks passed");
    }
}

