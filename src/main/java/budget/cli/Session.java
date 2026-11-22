package budget.cli;

import budget.core.entity.User;
import budget.core.entity.Wallet;

public class Session {
    private User user;
    private Wallet wallet;

    public boolean isLoggedIn() {
        return user != null && wallet != null;
    }

    public User getUser() {
        return user;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void set(User user, Wallet wallet) {
        this.user = user;
        this.wallet = wallet;
    }

    public void clear() {
        this.user = null;
        this.wallet = null;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }
}
