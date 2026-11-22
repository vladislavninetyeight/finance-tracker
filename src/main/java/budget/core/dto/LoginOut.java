package budget.core.dto;

import budget.core.entity.User;
import budget.core.entity.Wallet;

public class LoginOut {
    private final User user;
    private final Wallet wallet;

    public LoginOut(User user, Wallet wallet) {
        this.user = user;
        this.wallet = wallet;
    }

    public User getUser() {
        return user;
    }

    public Wallet getWallet() {
        return wallet;
    }
}
