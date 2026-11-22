package budget.core.contracts;

import budget.core.entity.Wallet;

import java.util.Optional;

public interface WalletGateway {
    Optional<Wallet> load(String login);

    void save(Wallet wallet);
}
