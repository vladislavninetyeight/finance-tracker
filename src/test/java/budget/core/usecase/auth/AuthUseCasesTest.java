package budget.core.usecase.auth;

import budget.core.AppException;
import budget.core.dto.LoginIn;
import budget.core.dto.RegisterIn;
import budget.core.service.PasswordHasher;
import budget.support.InMemoryUserGateway;
import budget.support.InMemoryWalletGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthUseCasesTest {
    private InMemoryUserGateway users;
    private InMemoryWalletGateway wallets;
    private RegisterUser registerUser;
    private LoginUser loginUser;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserGateway();
        wallets = new InMemoryWalletGateway();
        PasswordHasher hasher = new PasswordHasher();
        registerUser = new RegisterUser(users, wallets, hasher);
        loginUser = new LoginUser(users, wallets, hasher);
    }

    @Test
    void registerAndLoginSuccess() {
        registerUser.execute(new RegisterIn("alice", "secret"));
        var out = loginUser.execute(new LoginIn("alice", "secret"));
        assertEquals("alice", out.getUser().getLogin());
        assertTrue(wallets.load("alice").isPresent());
    }

    @Test
    void duplicateRegisterFails() {
        registerUser.execute(new RegisterIn("alice", "secret"));
        assertThrows(AppException.class, () -> registerUser.execute(new RegisterIn("alice", "x")));
    }

    @Test
    void wrongPasswordFails() {
        registerUser.execute(new RegisterIn("alice", "secret"));
        assertThrows(AppException.class, () -> loginUser.execute(new LoginIn("alice", "bad")));
    }

    @Test
    void emptyLoginFails() {
        assertThrows(AppException.class, () -> registerUser.execute(new RegisterIn("  ", "x")));
    }
}
