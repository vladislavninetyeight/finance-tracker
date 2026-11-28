package budget.infra.file;

import budget.core.AppException;
import budget.core.contracts.ReportGateway;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import com.google.gson.Gson;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Collectors;

public class FileReportGateway implements ReportGateway {
    private final Gson gson = JsonStore.gson();

    @Override
    public void export(Wallet wallet, String format, String path) {
        Path target = Path.of(path);
        try {
            if ("json".equalsIgnoreCase(format)) {
                Files.writeString(target, gson.toJson(wallet), StandardCharsets.UTF_8);
                return;
            }
            if ("csv".equalsIgnoreCase(format)) {
                Files.writeString(target, toCsv(wallet), StandardCharsets.UTF_8);
                return;
            }
            throw new AppException("Формат экспорта: json или csv");
        } catch (IOException e) {
            throw new AppException("Не удалось сохранить файл: " + path, e);
        }
    }

    @Override
    public Wallet importFrom(Wallet current, String format, String path) {
        Path source = Path.of(path);
        try {
            if ("json".equalsIgnoreCase(format)) {
                return importJson(current, source);
            }
            if ("csv".equalsIgnoreCase(format)) {
                return importCsv(current, source);
            }
            throw new AppException("Формат импорта: json или csv");
        } catch (IOException e) {
            throw new AppException("Не удалось прочитать файл: " + path, e);
        }
    }

    private Wallet importJson(Wallet current, Path path) throws IOException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        Wallet imported = gson.fromJson(json, Wallet.class);
        if (imported == null) {
            throw new AppException("Файл JSON пустой или повреждён");
        }
        imported.setUserId(current.getUserId());
        imported.setLogin(current.getLogin());
        if (imported.getCategories() == null) {
            imported.setCategories(new java.util.LinkedHashMap<>());
        }
        if (imported.getOperations() == null) {
            imported.setOperations(new java.util.ArrayList<>());
        }
        return imported;
    }

    private Wallet importCsv(Wallet wallet, Path path) throws IOException {
        java.util.List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new AppException("CSV-файл пустой");
        }
        int start = lines.get(0).toLowerCase().startsWith("id,") ? 1 : 0;
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 5) {
                throw new AppException("Некорректная строка CSV: " + line);
            }
            OperationType type = OperationType.valueOf(parts[1].trim().toUpperCase());
            BigDecimal amount = new BigDecimal(parts[2].trim());
            String category = parts[3].trim().toLowerCase();
            LocalDate date = LocalDate.parse(parts[4].trim());
            if (!wallet.getCategories().containsKey(category)) {
                wallet.getCategories().put(category, new Category(category, BigDecimal.ZERO));
            }
            String id = parts[0].trim().isEmpty() ? UUID.randomUUID().toString() : parts[0].trim();
            wallet.getOperations().add(new Operation(id, type, amount, category, date));
        }
        return wallet;
    }

    private String toCsv(Wallet wallet) {
        String header = "id,type,amount,category,date";
        String rows = wallet.getOperations().stream()
                .map(this::row)
                .collect(Collectors.joining("\n"));
        return header + "\n" + rows + (rows.isEmpty() ? "" : "\n");
    }

    private String row(Operation op) {
        return String.join(",",
                op.getId(),
                op.getType().name(),
                op.getAmount().toPlainString(),
                op.getCategory(),
                op.getDate().toString());
    }
}
