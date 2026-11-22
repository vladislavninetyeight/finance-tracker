package budget.core.usecase.wallet;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.dto.AddOperationIn;
import budget.core.dto.OperationResult;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.core.service.BudgetAlertService;

import java.math.BigDecimal;
import java.util.UUID;

public class AddOperation {
    private final WalletGateway walletGateway;
    private final BudgetAlertService alertService;

    public AddOperation(WalletGateway walletGateway, BudgetAlertService alertService) {
        this.walletGateway = walletGateway;
        this.alertService = alertService;
    }

    public OperationResult execute(Wallet wallet, AddOperationIn in) {
        if (in.getAmount() == null || in.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException("Сумма должна быть положительным числом");
        }
        if (in.getCategory() == null || in.getCategory().isBlank()) {
            throw new AppException("Укажите категорию");
        }
        if (in.getDate() == null) {
            throw new AppException("Укажите дату операции");
        }

        String categoryKey = in.getCategory().trim().toLowerCase();
        wallet.requireCategory(categoryKey);

        Operation operation = new Operation(
                UUID.randomUUID().toString(),
                in.getType(),
                in.getAmount(),
                categoryKey,
                in.getDate()
        );
        wallet.getOperations().add(operation);
        walletGateway.save(wallet);

        OperationResult result = new OperationResult(wallet, operation);
        if (in.getType() == OperationType.EXPENSE) {
            Category category = wallet.getCategories().get(categoryKey);
            result.getAlerts().addAll(alertService.alertsForCategory(wallet, category));
        }
        result.getAlerts().addAll(balanceAlerts(wallet));
        return result;
    }

    private java.util.List<String> balanceAlerts(Wallet wallet) {
        java.util.List<String> alerts = new java.util.ArrayList<>();
        BigDecimal balance = wallet.balance();
        if (balance.compareTo(BigDecimal.ZERO) == 0) {
            alerts.add("Баланс равен нулю.");
        } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
            alerts.add("Баланс отрицательный: " + balance + ".");
        }
        return alerts;
    }
}
