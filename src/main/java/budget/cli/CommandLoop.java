package budget.cli;

import budget.cli.validation.InputValidator;
import budget.core.AppException;
import budget.core.dto.AddOperationIn;
import budget.core.dto.LoginIn;
import budget.core.dto.LoginOut;
import budget.core.dto.OperationResult;
import budget.core.dto.RegisterIn;
import budget.core.dto.StatsIn;
import budget.core.dto.StatsOut;
import budget.core.entity.OperationType;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public class CommandLoop {
    private final AppServices services;
    private final Session session = new Session();

    public CommandLoop(AppServices services) {
        this.services = services;
    }

    public void run(Scanner scanner) {
        System.out.println("Finance Tracker. Введите help для списка команд.");
        while (true) {
            System.out.print(prompt());
            if (!scanner.hasNextLine()) {
                saveIfNeeded();
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                if (!handle(line)) {
                    break;
                }
            } catch (AppException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private String prompt() {
        if (session.isLoggedIn()) {
            return session.getUser().getLogin() + "> ";
        }
        return "> ";
    }

    private boolean handle(String line) {
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toLowerCase(Locale.ROOT);

        switch (cmd) {
            case "help" -> HelpPrinter.print();
            case "register" -> register(parts);
            case "login" -> login(parts);
            case "logout" -> logout();
            case "exit" -> {
                saveIfNeeded();
                System.out.println("Данные сохранены. Выход.");
                return false;
            }
            case "category" -> category(parts);
            case "budget" -> budget(parts);
            case "add" -> add(parts);
            case "stats" -> stats(parts);
            case "balance" -> balance();
            case "export" -> exportCmd(parts);
            case "import" -> importCmd(parts);
            default -> throw new AppException("Неизвестная команда: " + cmd + ". Введите help.");
        }
        return true;
    }

    private void register(String[] parts) {
        InputValidator.requireArgs(parts, 3, "register <login> <password>");
        services.registerUser.execute(new RegisterIn(parts[1], parts[2]));
        System.out.println("Пользователь зарегистрирован: " + parts[1]);
    }

    private void login(String[] parts) {
        InputValidator.requireArgs(parts, 3, "login <login> <password>");
        if (session.isLoggedIn()) {
            services.saveWallet.execute(session.getWallet());
        }
        LoginOut out = services.loginUser.execute(new LoginIn(parts[1], parts[2]));
        session.set(out.getUser(), out.getWallet());
        System.out.println("Вход выполнен. Баланс: " + out.getWallet().balance());
    }

    private void logout() {
        requireLogin();
        services.saveWallet.execute(session.getWallet());
        System.out.println("Сохранено. Пользователь " + session.getUser().getLogin() + " вышел.");
        session.clear();
    }

    private void category(String[] parts) {
        requireLogin();
        InputValidator.requireArgs(parts, 2, "category add|rename|list ...");
        String action = parts[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case "add" -> {
                InputValidator.requireArgs(parts, 3, "category add <name>");
                services.addCategory.execute(session.getWallet(), parts[2]);
                System.out.println("Категория добавлена: " + parts[2].toLowerCase(Locale.ROOT));
            }
            case "rename" -> {
                InputValidator.requireArgs(parts, 4, "category rename <old> <new>");
                services.renameCategory.execute(session.getWallet(), parts[2], parts[3]);
                System.out.println("Категория переименована: " + parts[2] + " -> " + parts[3]);
            }
            case "list" -> TablePrinter.printCategories(session.getWallet());
            default -> throw new AppException("category: add | rename | list");
        }
    }

    private void budget(String[] parts) {
        requireLogin();
        InputValidator.requireArgs(parts, 4, "budget set|edit <category> <limit>");
        String action = parts[1].toLowerCase(Locale.ROOT);
        if (!action.equals("set") && !action.equals("edit")) {
            throw new AppException("budget: set | edit");
        }
        BigDecimal limit = InputValidator.parseNonNegative(parts[3]);
        services.setBudget.execute(session.getWallet(), parts[2], limit);
        System.out.println("Бюджет для \"" + parts[2].toLowerCase(Locale.ROOT) + "\": " + limit);
    }

    private void add(String[] parts) {
        requireLogin();
        InputValidator.requireArgs(parts, 4, "add income|expense <sum> <category> [date]");
        OperationType type = parseType(parts[1]);
        BigDecimal amount = InputValidator.parseAmount(parts[2]);
        String category = parts[3];
        LocalDate date = parts.length >= 5 ? InputValidator.parseDate(parts[4]) : LocalDate.now();
        OperationResult result = services.addOperation.execute(
                session.getWallet(),
                new AddOperationIn(type, amount, category, date)
        );
        session.setWallet(result.getWallet());
        System.out.println("Операция добавлена. Баланс: " + result.getWallet().balance());
        for (String alert : result.getAlerts()) {
            System.out.println("! " + alert);
        }
    }

    private void stats(String[] parts) {
        requireLogin();
        LocalDate from = null;
        LocalDate to = null;
        Set<String> categories = new HashSet<>();
        for (int i = 1; i < parts.length; i++) {
            switch (parts[i]) {
                case "--from" -> {
                    InputValidator.requireArgs(parts, i + 2, "stats --from YYYY-MM-DD");
                    from = InputValidator.parseDate(parts[++i]);
                }
                case "--to" -> {
                    InputValidator.requireArgs(parts, i + 2, "stats --to YYYY-MM-DD");
                    to = InputValidator.parseDate(parts[++i]);
                }
                case "--category" -> {
                    InputValidator.requireArgs(parts, i + 2, "stats --category a,b");
                    Arrays.stream(parts[++i].split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(s -> s.toLowerCase(Locale.ROOT))
                            .forEach(categories::add);
                }
                default -> throw new AppException("Неизвестный аргумент stats: " + parts[i]);
            }
        }
        StatsOut out = services.getStats.execute(session.getWallet(), new StatsIn(from, to, categories));
        TablePrinter.printStats(out);
    }

    private void balance() {
        requireLogin();
        System.out.println("Текущий баланс: " + session.getWallet().balance());
    }

    private void exportCmd(String[] parts) {
        requireLogin();
        InputValidator.requireArgs(parts, 3, "export json|csv <path>");
        services.exportWallet.execute(session.getWallet(), parts[1], Path.of(parts[2]));
        System.out.println("Экспорт выполнен: " + parts[2]);
    }

    private void importCmd(String[] parts) {
        requireLogin();
        InputValidator.requireArgs(parts, 3, "import json|csv <path>");
        session.setWallet(services.importWallet.execute(session.getWallet(), parts[1], Path.of(parts[2])));
        System.out.println("Импорт выполнен. Операций: " + session.getWallet().getOperations().size());
    }

    private OperationType parseType(String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "income" -> OperationType.INCOME;
            case "expense" -> OperationType.EXPENSE;
            default -> throw new AppException("Тип операции: income или expense");
        };
    }

    private void requireLogin() {
        if (!session.isLoggedIn()) {
            throw new AppException("Сначала выполните login");
        }
    }

    private void saveIfNeeded() {
        if (session.isLoggedIn()) {
            services.saveWallet.execute(session.getWallet());
        }
    }
}
