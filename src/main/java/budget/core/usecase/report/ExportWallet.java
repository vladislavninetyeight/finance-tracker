package budget.core.usecase.report;

import budget.core.AppException;
import budget.core.entity.Operation;
import budget.core.entity.Wallet;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.stream.Collectors;

public class ExportWallet {
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .create();

    public void execute(Wallet wallet, String format, Path path) {
        try {
            if ("json".equalsIgnoreCase(format)) {
                Files.writeString(path, gson.toJson(wallet), StandardCharsets.UTF_8);
                return;
            }
            if ("csv".equalsIgnoreCase(format)) {
                Files.writeString(path, toCsv(wallet), StandardCharsets.UTF_8);
                return;
            }
            throw new AppException("Формат экспорта: json или csv");
        } catch (IOException e) {
            throw new AppException("Не удалось сохранить файл: " + path, e);
        }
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
