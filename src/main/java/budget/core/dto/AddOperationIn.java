package budget.core.dto;

import budget.core.entity.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AddOperationIn {
    private final OperationType type;
    private final BigDecimal amount;
    private final String category;
    private final LocalDate date;

    public AddOperationIn(OperationType type, BigDecimal amount, String category, LocalDate date) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public OperationType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }
}
