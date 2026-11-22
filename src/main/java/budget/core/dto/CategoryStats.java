package budget.core.dto;

import java.math.BigDecimal;

public class CategoryStats {
    private final String name;
    private final BigDecimal income;
    private final BigDecimal expense;
    private final BigDecimal budgetLimit;
    private final BigDecimal budgetRemaining;

    public CategoryStats(String name, BigDecimal income, BigDecimal expense,
                         BigDecimal budgetLimit, BigDecimal budgetRemaining) {
        this.name = name;
        this.income = income;
        this.expense = expense;
        this.budgetLimit = budgetLimit;
        this.budgetRemaining = budgetRemaining;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public BigDecimal getBudgetRemaining() {
        return budgetRemaining;
    }
}
