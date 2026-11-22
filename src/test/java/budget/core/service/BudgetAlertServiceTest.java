package budget.core.service;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BudgetAlertServiceTest {
    private final BudgetAlertService service = new BudgetAlertService();

    @Test
    void warnsAtEightyPercent() {
        Wallet wallet = walletWithExpense("food", "80", "100");
        List<String> alerts = service.alertsForCategory(wallet, wallet.getCategories().get("food"));
        assertTrue(alerts.stream().anyMatch(a -> a.contains("80%")));
    }

    @Test
    void warnsOnOverspend() {
        Wallet wallet = walletWithExpense("food", "120", "100");
        List<String> alerts = service.alertsForCategory(wallet, wallet.getCategories().get("food"));
        assertTrue(alerts.stream().anyMatch(a -> a.contains("Перерасход")));
    }

    @Test
    void warnsOnZeroBalance() {
        Wallet wallet = new Wallet("1", "u");
        List<String> alerts = service.alertsForWallet(wallet);
        assertTrue(alerts.stream().anyMatch(a -> a.contains("нулю")));
    }

    @Test
    void noAlertWithoutBudget() {
        Wallet wallet = new Wallet("1", "u");
        wallet.getCategories().put("food", new Category("food", BigDecimal.ZERO));
        wallet.getOperations().add(new Operation("1", OperationType.EXPENSE,
                new BigDecimal("50"), "food", LocalDate.now()));
        assertTrue(service.alertsForCategory(wallet, wallet.getCategories().get("food")).isEmpty());
        assertFalse(service.alertsForWallet(wallet).isEmpty());
    }

    private Wallet walletWithExpense(String category, String spent, String limit) {
        Wallet wallet = new Wallet("1", "u");
        wallet.getCategories().put(category, new Category(category, new BigDecimal(limit)));
        wallet.getOperations().add(new Operation("1", OperationType.EXPENSE,
                new BigDecimal(spent), category, LocalDate.now()));
        return wallet;
    }
}
