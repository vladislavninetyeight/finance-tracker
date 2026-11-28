package budget.core.usecase.report;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.support.InMemoryReportGateway;
import budget.support.InMemoryWalletGateway;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportImportTest {
    @Test
    void exportImportJsonRoundTrip() {
        Wallet wallet = new Wallet("1", "alice");
        wallet.getCategories().put("food", new Category("food", new BigDecimal("100")));
        wallet.getOperations().add(new Operation("op1", OperationType.EXPENSE,
                new BigDecimal("12"), "food", LocalDate.of(2026, 11, 1)));

        InMemoryReportGateway reports = new InMemoryReportGateway();
        new ExportWallet(reports).execute(wallet, "json", "w.json");

        InMemoryWalletGateway gw = new InMemoryWalletGateway();
        Wallet target = new Wallet("1", "alice");
        gw.save(target);
        Wallet imported = new ImportWallet(reports, gw).execute(target, "json", "w.json");
        assertEquals(1, imported.getOperations().size());
        assertEquals(LocalDate.of(2026, 11, 1), imported.getOperations().get(0).getDate());
        assertEquals(1, gw.load("alice").orElseThrow().getOperations().size());
    }

    @Test
    void exportCsvCreatesHeader() {
        Wallet wallet = new Wallet("1", "alice");
        InMemoryReportGateway reports = new InMemoryReportGateway();
        new ExportWallet(reports).execute(wallet, "csv", "w.csv");
        assertTrue(reports.csvAt("w.csv").startsWith("id,type,amount,category,date"));
    }
}
