package budget.core.contracts;

import budget.core.entity.User;

import java.util.Optional;

public interface UserGateway {
    Optional<User> findByLogin(String login);

    boolean exists(String login);

    void save(User user);
}
