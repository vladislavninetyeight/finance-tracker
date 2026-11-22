package budget.core.entity;

import java.math.BigDecimal;

public class Category {
    private String name;
    private BigDecimal budgetLimit;

    public Category() {
    }

    public Category(String name, BigDecimal budgetLimit) {
        this.name = name;
        this.budgetLimit = budgetLimit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public void setBudgetLimit(BigDecimal budgetLimit) {
        this.budgetLimit = budgetLimit;
    }
}
