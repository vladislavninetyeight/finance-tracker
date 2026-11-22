package budget.infra.file;

import budget.core.AppException;
import budget.core.contracts.UserGateway;
import budget.core.entity.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserFileGateway implements UserGateway {
    private final Path file;
    private final Gson gson = JsonStore.gson();
    private final Type listType = new TypeToken<List<User>>() {
    }.getType();

    public UserFileGateway(Path dataDir) {
        this.file = dataDir.resolve("users.json");
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return loadAll().stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    @Override
    public boolean exists(String login) {
        return findByLogin(login).isPresent();
    }

    @Override
    public void save(User user) {
        List<User> users = loadAll();
        users.removeIf(u -> u.getLogin().equalsIgnoreCase(user.getLogin()));
        users.add(user);
        writeAll(users);
    }

    private List<User> loadAll() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            List<User> users = gson.fromJson(json, listType);
            return users == null ? new ArrayList<>() : users;
        } catch (IOException e) {
            throw new AppException("Не удалось прочитать пользователей", e);
        }
    }

    private void writeAll(List<User> users) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, gson.toJson(users), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AppException("Не удалось сохранить пользователей", e);
        }
    }
}
