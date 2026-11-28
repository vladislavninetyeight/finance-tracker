package budget.infra.file;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileReportGatewayTest {
    @TempDir
    Path temp;

    private final FileReportGateway gateway = new FileReportGateway();

    @Test
    void jsonRoundTripPreservesDate() {
        Wallet wallet = new Wallet("1", "alice");
        wallet.getCategories().put("food", new Category("food", new BigDecimal("100")));
        wallet.getOperations().add(new Operation("op1", OperationType.EXPENSE,
                new BigDecimal("12"), "food", LocalDate.of(2026, 11, 1)));

        Path file = temp.resolve("w.json");
        gateway.export(wallet, "json", file.toString());

        Wallet imported = gateway.importFrom(new Wallet("1", "alice"), "json", file.toString());
        assertEquals(1, imported.getOperations().size());
        assertEquals(LocalDate.of(2026, 11, 1), imported.getOperations().get(0).getDate());
    }

    @Test
    void csvExportWritesHeader() throws Exception {
        Path file = temp.resolve("w.csv");
        gateway.export(new Wallet("1", "alice"), "csv", file.toString());
        assertTrue(Files.readString(file).startsWith("id,type,amount,category,date"));
    }
}
