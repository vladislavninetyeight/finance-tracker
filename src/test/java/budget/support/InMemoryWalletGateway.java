package budget.support;

import budget.core.contracts.WalletGateway;
import budget.core.entity.Wallet;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryWalletGateway implements WalletGateway {
    private final Map<String, Wallet> wallets = new HashMap<>();

    @Override
    public Optional<Wallet> load(String login) {
        return Optional.ofNullable(wallets.get(login.toLowerCase()));
    }

    @Override
    public void save(Wallet wallet) {
        wallets.put(wallet.getLogin().toLowerCase(), wallet);
    }
}
