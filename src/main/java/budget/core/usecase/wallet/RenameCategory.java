package budget.core.usecase.wallet;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.Wallet;

public class RenameCategory {
    private final WalletGateway walletGateway;

    public RenameCategory(WalletGateway walletGateway) {
        this.walletGateway = walletGateway;
    }

    public Wallet execute(Wallet wallet, String oldName, String newName) {
        if (oldName == null || oldName.isBlank() || newName == null || newName.isBlank()) {
            throw new AppException("Укажите старое и новое имя категории");
        }
        String from = oldName.trim().toLowerCase();
        String to = newName.trim().toLowerCase();
        Category category = wallet.getCategories().get(from);
        if (category == null) {
            throw new AppException("Неизвестная категория: " + from);
        }
        if (wallet.getCategories().containsKey(to) && !from.equals(to)) {
            throw new AppException("Категория уже существует: " + to);
        }

        wallet.getCategories().remove(from);
        category.setName(to);
        wallet.getCategories().put(to, category);
        for (Operation op : wallet.getOperations()) {
            if (op.getCategory().equalsIgnoreCase(from)) {
                op.setCategory(to);
            }
        }
        walletGateway.save(wallet);
        return wallet;
    }
}
