package budget.cli.validation;

import budget.core.AppException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class InputValidator {
    private InputValidator() {
    }

    public static void requireArgs(String[] parts, int min, String usage) {
        if (parts.length < min) {
            throw new AppException("Недостаточно аргументов. Пример: " + usage);
        }
    }

    public static BigDecimal parseAmount(String raw) {
        try {
            BigDecimal value = new BigDecimal(raw.replace(',', '.'));
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                throw new AppException("Сумма должна быть больше нуля");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new AppException("Некорректное число: " + raw);
        }
    }

    public static BigDecimal parseNonNegative(String raw) {
        try {
            BigDecimal value = new BigDecimal(raw.replace(',', '.'));
            if (value.compareTo(BigDecimal.ZERO) < 0) {
                throw new AppException("Значение не может быть отрицательным");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new AppException("Некорректное число: " + raw);
        }
    }

    public static LocalDate parseDate(String raw) {
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new AppException("Дата должна быть в формате YYYY-MM-DD");
        }
    }

    public static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new AppException(field + " не может быть пустым");
        }
        return value.trim();
    }
}
