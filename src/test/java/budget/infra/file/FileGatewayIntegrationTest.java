package budget.infra.file;

import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.User;
import budget.core.entity.Wallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGatewayIntegrationTest {
    @TempDir
    Path temp;

    @Test
    void userRoundTrip() {
        UserFileGateway users = new UserFileGateway(temp);
        users.save(new User("1", "bob", "hash", "salt"));
        assertTrue(users.exists("bob"));
        assertEquals("hash", users.findByLogin("bob").orElseThrow().getPasswordHash());
    }

    @Test
    void walletRoundTrip() {
        WalletFileGateway wallets = new WalletFileGateway(temp);
        Wallet wallet = new Wallet("1", "bob");
        wallet.getCategories().put("food", new Category("food", new BigDecimal("100")));
        wallet.getOperations().add(new Operation("op1", OperationType.EXPENSE,
                new BigDecimal("12.5"), "food", LocalDate.of(2026, 11, 1)));
        wallets.save(wallet);

        Wallet loaded = wallets.load("bob").orElseThrow();
        assertEquals(1, loaded.getOperations().size());
        assertEquals(LocalDate.of(2026, 11, 1), loaded.getOperations().get(0).getDate());
        assertEquals(new BigDecimal("100"), loaded.getCategories().get("food").getBudgetLimit());
    }
}
