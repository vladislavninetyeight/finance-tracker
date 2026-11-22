package budget.cli;

import budget.core.dto.CategoryStats;
import budget.core.dto.StatsOut;
import budget.core.entity.Category;
import budget.core.entity.Wallet;

import java.math.BigDecimal;
import java.util.Locale;

public final class TablePrinter {
    private TablePrinter() {
    }

    public static void printCategories(Wallet wallet) {
        System.out.printf(Locale.ROOT, "%-16s %12s%n", "CATEGORY", "BUDGET");
        System.out.println("-".repeat(30));
        if (wallet.getCategories().isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        for (Category c : wallet.getCategories().values()) {
            BigDecimal limit = c.getBudgetLimit() == null ? BigDecimal.ZERO : c.getBudgetLimit();
            System.out.printf(Locale.ROOT, "%-16s %12s%n", c.getName(), limit.toPlainString());
        }
    }

    public static void printStats(StatsOut stats) {
        if (stats.isEmpty()) {
            for (String alert : stats.getAlerts()) {
                System.out.println(alert);
            }
            return;
        }
        System.out.printf(Locale.ROOT, "Баланс: %s | Доходы: %s | Расходы: %s%n",
                stats.getBalance().toPlainString(),
                stats.getTotalIncome().toPlainString(),
                stats.getTotalExpense().toPlainString());
        System.out.printf(Locale.ROOT, "%-14s %10s %10s %10s %12s%n",
                "CATEGORY", "INCOME", "EXPENSE", "LIMIT", "REMAINING");
        System.out.println("-".repeat(60));
        for (CategoryStats row : stats.getCategories()) {
            String remaining = row.getBudgetRemaining() == null
                    ? "-"
                    : row.getBudgetRemaining().toPlainString();
            System.out.printf(Locale.ROOT, "%-14s %10s %10s %10s %12s%n",
                    row.getName(),
                    row.getIncome().toPlainString(),
                    row.getExpense().toPlainString(),
                    row.getBudgetLimit().toPlainString(),
                    remaining);
        }
        for (String alert : stats.getAlerts()) {
            System.out.println("! " + alert);
        }
    }
}
