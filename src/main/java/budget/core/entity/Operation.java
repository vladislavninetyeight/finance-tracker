package budget.core.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Operation {
    private String id;
    private OperationType type;
    private BigDecimal amount;
    private String category;
    private LocalDate date;

    public Operation() {
    }

    public Operation(String id, OperationType type, BigDecimal amount, String category, LocalDate date) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public OperationType getType() {
        return type;
    }

    public void setType(OperationType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
