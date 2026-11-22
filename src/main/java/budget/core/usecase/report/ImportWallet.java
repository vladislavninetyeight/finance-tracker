package budget.core.usecase.report;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Category;
import budget.core.entity.Operation;
import budget.core.entity.OperationType;
import budget.core.entity.Wallet;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

public class ImportWallet {
    private final WalletGateway walletGateway;
    private final Gson gson;

    public ImportWallet(WalletGateway walletGateway) {
        this.walletGateway = walletGateway;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
                .create();
    }

    public Wallet execute(Wallet wallet, String format, Path path) {
        try {
            if ("json".equalsIgnoreCase(format)) {
                return importJson(wallet, path);
            }
            if ("csv".equalsIgnoreCase(format)) {
                return importCsv(wallet, path);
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
        walletGateway.save(imported);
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
        walletGateway.save(wallet);
        return wallet;
    }
}
