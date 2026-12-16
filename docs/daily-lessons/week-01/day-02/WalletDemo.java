import java.util.Objects;

public class WalletDemo {
    interface FeePolicy { long fee(long cents); }
    static final class Wallet {
        private final String id;
        private long balance;
        Wallet(String id, long initial) {
            this.id = Objects.requireNonNull(id);
            if (id.isBlank() || initial < 0) throw new IllegalArgumentException();
            balance = initial;
        }
        long balance() { return balance; }
        void credit(long cents) {
            if (cents <= 0) throw new IllegalArgumentException("Credit must be positive");
            balance = Math.addExact(balance, cents);
        }
        void debit(long cents) {
            if (cents <= 0 || cents > balance) throw new IllegalArgumentException("Invalid debit");
            balance -= cents;
        }
        void pay(long cents, FeePolicy policy) {
            if (cents <= 0) throw new IllegalArgumentException("Invalid payment");
            long fee = policy.fee(cents);
            if (fee < 0) throw new IllegalArgumentException("Invalid fee");
            debit(Math.addExact(cents, fee));
        }
    }
    public static void main(String[] args) {
        Wallet wallet = new Wallet("W1", 1000);
        Wallet alias = wallet;
        alias.credit(500);
        wallet.pay(200, amount -> 50);
        assert wallet.balance() == 1250;
        try {
            wallet.debit(2000);
            throw new AssertionError("Expected invalid debit");
        } catch (IllegalArgumentException expected) {
            assert alias.balance() == 1250;
        }
        System.out.println(wallet.id + " balance: " + wallet.balance() + " cents");
        System.out.println("All checks passed");
    }
}
