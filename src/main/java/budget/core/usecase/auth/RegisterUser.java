package budget.core.usecase.auth;

import budget.core.AppException;
import budget.core.contracts.UserGateway;
import budget.core.contracts.WalletGateway;
import budget.core.dto.RegisterIn;
import budget.core.entity.User;
import budget.core.entity.Wallet;
import budget.core.service.PasswordHasher;

import java.util.UUID;

public class RegisterUser {
    private final UserGateway userGateway;
    private final WalletGateway walletGateway;
    private final PasswordHasher passwordHasher;

    public RegisterUser(UserGateway userGateway, WalletGateway walletGateway, PasswordHasher passwordHasher) {
        this.userGateway = userGateway;
        this.walletGateway = walletGateway;
        this.passwordHasher = passwordHasher;
    }

    public void execute(RegisterIn in) {
        String login = in.getLogin().trim();
        if (login.isEmpty()) {
            throw new AppException("Логин не может быть пустым");
        }
        if (in.getPassword() == null || in.getPassword().isBlank()) {
            throw new AppException("Пароль не может быть пустым");
        }
        if (userGateway.exists(login)) {
            throw new AppException("Пользователь уже существует: " + login);
        }

        String salt = passwordHasher.newSalt();
        String hash = passwordHasher.hash(in.getPassword(), salt);
        User user = new User(UUID.randomUUID().toString(), login, hash, salt);
        userGateway.save(user);

        Wallet wallet = new Wallet(user.getId(), login);
        walletGateway.save(wallet);
    }
}
