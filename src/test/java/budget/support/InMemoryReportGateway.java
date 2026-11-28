package budget.support;

import budget.core.AppException;
import budget.core.contracts.ReportGateway;
import budget.core.entity.Wallet;

import java.util.HashMap;
import java.util.Map;

public class InMemoryReportGateway implements ReportGateway {
    private final Map<String, Wallet> snapshots = new HashMap<>();
    private final Map<String, String> csv = new HashMap<>();

    @Override
    public void export(Wallet wallet, String format, String path) {
        if ("json".equalsIgnoreCase(format)) {
            snapshots.put(path, copy(wallet));
            return;
        }
        if ("csv".equalsIgnoreCase(format)) {
            csv.put(path, "id,type,amount,category,date\n");
            return;
        }
        throw new AppException("Формат экспорта: json или csv");
    }

    @Override
    public Wallet importFrom(Wallet current, String format, String path) {
        if ("json".equalsIgnoreCase(format)) {
            Wallet imported = snapshots.get(path);
            if (imported == null) {
                throw new AppException("Файл не найден: " + path);
            }
            Wallet result = copy(imported);
            result.setUserId(current.getUserId());
            result.setLogin(current.getLogin());
            return result;
        }
        if ("csv".equalsIgnoreCase(format)) {
            if (!csv.containsKey(path)) {
                throw new AppException("Файл не найден: " + path);
            }
            return current;
        }
        throw new AppException("Формат импорта: json или csv");
    }

    public String csvAt(String path) {
        return csv.get(path);
    }

    private Wallet copy(Wallet source) {
        Wallet copy = new Wallet(source.getUserId(), source.getLogin());
        copy.setCategories(new java.util.LinkedHashMap<>(source.getCategories()));
        copy.setOperations(new java.util.ArrayList<>(source.getOperations()));
        return copy;
    }
}
