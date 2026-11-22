package budget.support;

import budget.core.contracts.UserGateway;
import budget.core.entity.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserGateway implements UserGateway {
    private final Map<String, User> users = new HashMap<>();

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login.toLowerCase()));
    }

    @Override
    public boolean exists(String login) {
        return users.containsKey(login.toLowerCase());
    }

    @Override
    public void save(User user) {
        users.put(user.getLogin().toLowerCase(), user);
    }
}
