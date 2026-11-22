package budget.core.usecase.auth;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Wallet;

public class SaveWallet {
    private final WalletGateway walletGateway;

    public SaveWallet(WalletGateway walletGateway) {
        this.walletGateway = walletGateway;
    }

    public void execute(Wallet wallet) {
        if (wallet == null) {
            throw new AppException("Нет активного кошелька для сохранения");
        }
        walletGateway.save(wallet);
    }
}
