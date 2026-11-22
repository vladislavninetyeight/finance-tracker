package budget.core.usecase.wallet;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Category;
import budget.core.entity.Wallet;

import java.math.BigDecimal;

public class SetBudget {
    private final WalletGateway walletGateway;

    public SetBudget(WalletGateway walletGateway) {
        this.walletGateway = walletGateway;
    }

    public Wallet execute(Wallet wallet, String categoryName, BigDecimal limit) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new AppException("Укажите категорию");
        }
        if (limit == null || limit.compareTo(BigDecimal.ZERO) < 0) {
            throw new AppException("Лимит бюджета не может быть отрицательным");
        }
        Category category = wallet.requireCategory(categoryName.trim());
        category.setBudgetLimit(limit);
        walletGateway.save(wallet);
        return wallet;
    }
}
