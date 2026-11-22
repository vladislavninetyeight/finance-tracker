package budget.core.usecase.report;

import budget.core.dto.CategoryStats;
import budget.core.dto.StatsIn;
import budget.core.dto.StatsOut;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.core.service.BudgetAlertService;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class GetStats {
    private final BudgetAlertService alertService;

    public GetStats(BudgetAlertService alertService) {
        this.alertService = alertService;
    }

    public StatsOut execute(Wallet wallet, StatsIn in) {
        List<Operation> filtered = wallet.getOperations().stream()
                .filter(op -> in.getFrom() == null || !op.getDate().isBefore(in.getFrom()))
                .filter(op -> in.getTo() == null || !op.getDate().isAfter(in.getTo()))
                .filter(op -> in.getCategories().isEmpty()
                        || in.getCategories().contains(op.getCategory().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            StatsOut empty = new StatsOut(wallet.balance(), BigDecimal.ZERO, BigDecimal.ZERO, true);
            empty.getAlerts().add("Нет данных по выбранным фильтрам.");
            return empty;
        }

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        Set<String> names = new LinkedHashSet<>();
        for (Operation op : filtered) {
            names.add(op.getCategory().toLowerCase(Locale.ROOT));
            if (op.getType() == OperationType.INCOME) {
                income = income.add(op.getAmount());
            } else {
                expense = expense.add(op.getAmount());
            }
        }

        if (!in.getCategories().isEmpty()) {
            names = new LinkedHashSet<>(in.getCategories());
        } else {
            names.addAll(wallet.getCategories().keySet());
        }

        StatsOut out = new StatsOut(wallet.balance(), income, expense, false);
        for (String name : names) {
            BigDecimal catIncome = BigDecimal.ZERO;
            BigDecimal catExpense = BigDecimal.ZERO;
            for (Operation op : filtered) {
                if (!op.getCategory().equalsIgnoreCase(name)) {
                    continue;
                }
                if (op.getType() == OperationType.INCOME) {
                    catIncome = catIncome.add(op.getAmount());
                } else {
                    catExpense = catExpense.add(op.getAmount());
                }
            }
            Category category = wallet.getCategories().get(name);
            BigDecimal limit = category == null || category.getBudgetLimit() == null
                    ? BigDecimal.ZERO
                    : category.getBudgetLimit();
            BigDecimal remaining = limit.compareTo(BigDecimal.ZERO) > 0
                    ? limit.subtract(catExpense)
                    : null;
            out.getCategories().add(new CategoryStats(name, catIncome, catExpense, limit, remaining));
        }

        out.getAlerts().addAll(alertService.alertsForWallet(wallet));
        return out;
    }
}
