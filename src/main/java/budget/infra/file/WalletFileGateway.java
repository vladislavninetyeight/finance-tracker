package budget.infra.file;

import budget.core.AppException;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Wallet;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class WalletFileGateway implements WalletGateway {
    private final Path walletsDir;
    private final Gson gson = JsonStore.gson();

    public WalletFileGateway(Path dataDir) {
        this.walletsDir = dataDir.resolve("wallets");
    }

    @Override
    public Optional<Wallet> load(String login) {
        Path file = walletsDir.resolve(login.toLowerCase() + ".json");
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            Wallet wallet = gson.fromJson(json, Wallet.class);
            return Optional.ofNullable(wallet);
        } catch (IOException e) {
            throw new AppException("Не удалось загрузить кошелёк", e);
        }
    }

    @Override
    public void save(Wallet wallet) {
        try {
            Files.createDirectories(walletsDir);
            Path file = walletsDir.resolve(wallet.getLogin().toLowerCase() + ".json");
            Files.writeString(file, gson.toJson(wallet), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AppException("Не удалось сохранить кошелёк", e);
        }
    }
}
