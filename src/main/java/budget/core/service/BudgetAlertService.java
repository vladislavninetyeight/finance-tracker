package budget.core.service;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class BudgetAlertService {
    private static final BigDecimal THRESHOLD = new BigDecimal("0.80");

    public List<String> alertsForWallet(Wallet wallet) {
        List<String> alerts = new ArrayList<>();
        BigDecimal balance = wallet.balance();
        if (balance.compareTo(BigDecimal.ZERO) == 0) {
            alerts.add("Баланс равен нулю.");
        } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
            alerts.add("Баланс отрицательный: " + balance + ".");
        }

        for (Category category : wallet.getCategories().values()) {
            alerts.addAll(alertsForCategory(wallet, category));
        }
        return alerts;
    }

    public List<String> alertsForCategory(Wallet wallet, Category category) {
        List<String> alerts = new ArrayList<>();
        BigDecimal limit = category.getBudgetLimit();
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            return alerts;
        }

        BigDecimal spent = expenseForCategory(wallet, category.getName());
        if (spent.compareTo(limit) > 0) {
            alerts.add("Перерасход по категории \"" + category.getName() + "\": потрачено "
                    + spent + " из " + limit + ".");
            return alerts;
        }

        BigDecimal ratio = spent.divide(limit, 4, RoundingMode.HALF_UP);
        if (ratio.compareTo(THRESHOLD) >= 0) {
            alerts.add("Внимание: по категории \"" + category.getName() + "\" использовано "
                    + percent(ratio) + "% бюджета (" + spent + " из " + limit + ").");
        }
        return alerts;
    }

    public BigDecimal expenseForCategory(Wallet wallet, String categoryName) {
        BigDecimal sum = BigDecimal.ZERO;
        String key = categoryName.toLowerCase();
        for (Operation op : wallet.getOperations()) {
            if (op.getType() == OperationType.EXPENSE && op.getCategory().equalsIgnoreCase(key)) {
                sum = sum.add(op.getAmount());
            }
        }
        return sum;
    }

    private String percent(BigDecimal ratio) {
        return ratio.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).toPlainString();
    }
}
