package budget.core.usecase.report;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import budget.support.InMemoryWalletGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportImportTest {
    @TempDir
    Path temp;

    @Test
    void exportImportJsonRoundTrip() {
        Wallet wallet = new Wallet("1", "alice");
        wallet.getCategories().put("food", new Category("food", new BigDecimal("100")));
        wallet.getOperations().add(new Operation("op1", OperationType.EXPENSE,
                new BigDecimal("12"), "food", LocalDate.of(2026, 11, 1)));

        Path file = temp.resolve("w.json");
        new ExportWallet().execute(wallet, "json", file);

        InMemoryWalletGateway gw = new InMemoryWalletGateway();
        Wallet target = new Wallet("1", "alice");
        gw.save(target);
        Wallet imported = new ImportWallet(gw).execute(target, "json", file);
        assertEquals(1, imported.getOperations().size());
        assertEquals(LocalDate.of(2026, 11, 1), imported.getOperations().get(0).getDate());
    }

    @Test
    void exportCsvCreatesHeader() throws Exception {
        Wallet wallet = new Wallet("1", "alice");
        Path file = temp.resolve("w.csv");
        new ExportWallet().execute(wallet, "csv", file);
        String content = java.nio.file.Files.readString(file);
        assertTrue(content.startsWith("id,type,amount,category,date"));
    }
}
