package budget.core.usecase.wallet;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Category;
import budget.core.entity.Wallet;

import java.math.BigDecimal;

public class AddCategory {
    private final WalletGateway walletGateway;

    public AddCategory(WalletGateway walletGateway) {
        this.walletGateway = walletGateway;
    }

    public Wallet execute(Wallet wallet, String name) {
        if (name == null || name.isBlank()) {
            throw new AppException("Имя категории не может быть пустым");
        }
        String key = name.trim().toLowerCase();
        if (wallet.getCategories().containsKey(key)) {
            throw new AppException("Категория уже существует: " + key);
        }
        wallet.getCategories().put(key, new Category(key, BigDecimal.ZERO));
        walletGateway.save(wallet);
        return wallet;
    }
}
