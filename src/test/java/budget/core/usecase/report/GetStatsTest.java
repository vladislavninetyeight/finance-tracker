package budget.core.usecase.report;

import budget.core.dto.StatsIn;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.core.service.BudgetAlertService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GetStatsTest {
    private final GetStats getStats = new GetStats(new BudgetAlertService());

    @Test
    void filtersByPeriodAndCategory() {
        Wallet wallet = new Wallet("1", "u");
        wallet.getCategories().put("food", new Category("food", new BigDecimal("100")));
        wallet.getCategories().put("taxi", new Category("taxi", BigDecimal.ZERO));
        wallet.getOperations().add(new Operation("1", OperationType.EXPENSE,
                new BigDecimal("10"), "food", LocalDate.of(2026, 11, 1)));
        wallet.getOperations().add(new Operation("2", OperationType.EXPENSE,
                new BigDecimal("20"), "taxi", LocalDate.of(2026, 11, 2)));
        wallet.getOperations().add(new Operation("3", OperationType.EXPENSE,
                new BigDecimal("30"), "food", LocalDate.of(2026, 10, 1)));

        var out = getStats.execute(wallet, new StatsIn(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30),
                Set.of("food")
        ));
        assertEquals(new BigDecimal("10"), out.getTotalExpense());
        assertEquals(1, out.getCategories().size());
    }

    @Test
    void emptySelectionMessage() {
        Wallet wallet = new Wallet("1", "u");
        var out = getStats.execute(wallet, new StatsIn(null, null, Set.of("missing")));
        assertTrue(out.isEmpty());
        assertTrue(out.getAlerts().get(0).contains("Нет данных"));
    }
}
