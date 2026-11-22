package budget.core.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StatsOut {
    private final BigDecimal balance;
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;
    private final List<CategoryStats> categories = new ArrayList<>();
    private final List<String> alerts = new ArrayList<>();
    private final boolean empty;

    public StatsOut(BigDecimal balance, BigDecimal totalIncome, BigDecimal totalExpense, boolean empty) {
        this.balance = balance;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.empty = empty;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public List<CategoryStats> getCategories() {
        return categories;
    }

    public List<String> getAlerts() {
        return alerts;
    }

    public boolean isEmpty() {
        return empty;
    }
}
