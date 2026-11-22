package budget.core.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Wallet {
    private String userId;
    private String login;
    private Map<String, Category> categories = new LinkedHashMap<>();
    private List<Operation> operations = new ArrayList<>();

    public Wallet() {
    }

    public Wallet(String userId, String login) {
        this.userId = userId;
        this.login = login;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Map<String, Category> getCategories() {
        return categories;
    }

    public void setCategories(Map<String, Category> categories) {
        this.categories = categories;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    public BigDecimal balance() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Operation op : operations) {
            if (op.getType() == OperationType.INCOME) {
                sum = sum.add(op.getAmount());
            } else {
                sum = sum.subtract(op.getAmount());
            }
        }
        return sum;
    }

    public Category requireCategory(String name) {
        Category category = categories.get(name.toLowerCase());
        if (category == null) {
            throw new budget.core.AppException("Неизвестная категория: " + name);
        }
        return category;
    }
}
