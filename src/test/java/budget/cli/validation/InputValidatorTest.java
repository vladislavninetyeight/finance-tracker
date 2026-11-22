package budget.cli.validation;

import budget.core.AppException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {
    @Test
    void parsesAmount() {
        assertEquals(new BigDecimal("12.5"), InputValidator.parseAmount("12.5"));
    }

    @Test
    void rejectsBadAmount() {
        assertThrows(AppException.class, () -> InputValidator.parseAmount("abc"));
        assertThrows(AppException.class, () -> InputValidator.parseAmount("-1"));
    }

    @Test
    void parsesDate() {
        assertEquals(LocalDate.of(2026, 11, 22), InputValidator.parseDate("2026-11-22"));
    }

    @Test
    void rejectsBadDate() {
        assertThrows(AppException.class, () -> InputValidator.parseDate("22.11.2026"));
    }
}
