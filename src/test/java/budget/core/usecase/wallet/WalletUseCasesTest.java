package budget.core.usecase.wallet;

import budget.core.AppException;
import budget.core.dto.AddOperationIn;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.core.service.BudgetAlertService;
import budget.support.InMemoryWalletGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletUseCasesTest {
    private InMemoryWalletGateway wallets;
    private Wallet wallet;
    private AddCategory addCategory;
    private SetBudget setBudget;
    private AddOperation addOperation;
    private RenameCategory renameCategory;

    @BeforeEach
    void setUp() {
        wallets = new InMemoryWalletGateway();
        wallet = new Wallet("1", "alice");
        wallets.save(wallet);
        addCategory = new AddCategory(wallets);
        setBudget = new SetBudget(wallets);
        addOperation = new AddOperation(wallets, new BudgetAlertService());
        renameCategory = new RenameCategory(wallets);
    }

    @Test
    void addIncomeAndExpenseUpdatesBalance() {
        addCategory.execute(wallet, "food");
        addCategory.execute(wallet, "salary");
        addOperation.execute(wallet, new AddOperationIn(OperationType.INCOME,
                new BigDecimal("1000"), "salary", LocalDate.now()));
        addOperation.execute(wallet, new AddOperationIn(OperationType.EXPENSE,
                new BigDecimal("200"), "food", LocalDate.now()));
        assertEquals(new BigDecimal("800"), wallet.balance());
    }

    @Test
    void unknownCategoryRejected() {
        assertThrows(AppException.class, () -> addOperation.execute(wallet,
                new AddOperationIn(OperationType.EXPENSE, new BigDecimal("10"), "food", LocalDate.now())));
    }

    @Test
    void setBudgetStoresLimit() {
        addCategory.execute(wallet, "food");
        setBudget.execute(wallet, "food", new BigDecimal("500"));
        assertEquals(new BigDecimal("500"), wallet.getCategories().get("food").getBudgetLimit());
    }

    @Test
    void renameUpdatesOperations() {
        addCategory.execute(wallet, "food");
        addOperation.execute(wallet, new AddOperationIn(OperationType.EXPENSE,
                new BigDecimal("10"), "food", LocalDate.now()));
        renameCategory.execute(wallet, "food", "grocery");
        assertTrue(wallet.getCategories().containsKey("grocery"));
        assertEquals("grocery", wallet.getOperations().get(0).getCategory());
    }

    @Test
    void nonPositiveAmountRejected() {
        addCategory.execute(wallet, "food");
        assertThrows(AppException.class, () -> addOperation.execute(wallet,
                new AddOperationIn(OperationType.EXPENSE, BigDecimal.ZERO, "food", LocalDate.now())));
    }
}
