package budget.core.usecase.auth;

import budget.core.AppException;
import budget.core.contracts.UserGateway;
import budget.core.contracts.WalletGateway;
import budget.core.dto.LoginIn;
import budget.core.dto.LoginOut;
import budget.core.entity.User;
import budget.core.entity.Wallet;
import budget.core.service.PasswordHasher;

public class LoginUser {
    private final UserGateway userGateway;
    private final WalletGateway walletGateway;
    private final PasswordHasher passwordHasher;

    public LoginUser(UserGateway userGateway, WalletGateway walletGateway, PasswordHasher passwordHasher) {
        this.userGateway = userGateway;
        this.walletGateway = walletGateway;
        this.passwordHasher = passwordHasher;
    }

    public LoginOut execute(LoginIn in) {
        User user = userGateway.findByLogin(in.getLogin().trim())
                .orElseThrow(() -> new AppException("Пользователь не найден"));

        if (!passwordHasher.matches(in.getPassword(), user.getSalt(), user.getPasswordHash())) {
            throw new AppException("Неверный пароль");
        }

        Wallet wallet = walletGateway.load(user.getLogin())
                .orElseGet(() -> {
                    Wallet created = new Wallet(user.getId(), user.getLogin());
                    walletGateway.save(created);
                    return created;
                });

        return new LoginOut(user, wallet);
    }
}
