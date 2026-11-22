package budget.core.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashIsDeterministicForSameSalt() {
        String salt = "abc";
        assertTrue(hasher.hash("secret", salt).equals(hasher.hash("secret", salt)));
    }

    @Test
    void differentPasswordsDoNotMatch() {
        String salt = hasher.newSalt();
        String hash = hasher.hash("secret", salt);
        assertFalse(hasher.matches("other", salt, hash));
        assertTrue(hasher.matches("secret", salt, hash));
    }

    @Test
    void saltsDiffer() {
        assertNotEquals(hasher.newSalt(), hasher.newSalt());
    }
}
