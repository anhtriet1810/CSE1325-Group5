package supplydistribution;

import java.util.Arrays;
import java.util.HashMap;

/// backend file

/**
 * Keeps the user accounts and applies the account rules: unique usernames,
 * a minimum password length, matching passwords, and the login check.
 * Accounts are kept in memory only, so they are lost when the program closes.
 * Passwords are char[] (not String) so the caller can wipe them after use.
 */

public class AccountManager {
    public static final int MIN_PASSWORD_LENGTH = 4;

    private final HashMap<String, User> accounts = new HashMap<>();

    /**
     * Creates an account and returns it.
     * throws IllegalArgumentException describing the first problem found
     */
    public User createAccount(String username, AccessLevel role, char[] password, char[] confirm) {
        String name = username == null ? "" : username.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter a username.");
        }
        if (accounts.containsKey(name)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Choose an account type.");
        }
        if (password == null || password.length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (!Arrays.equals(password, confirm)) {
            throw new IllegalArgumentException("The passwords do not match.");
        }
        User user = new User(name, role, password); // User keeps its own copy of the password
        accounts.put(name, user);
        return user;
    }

    /**
     * Returns the user if the username, account type and password all match.
     * throws IllegalArgumentException if the account does not exist or the details
     * are wrong
     */
    public User login(String username, AccessLevel role, char[] password) {
        String name = username == null ? "" : username.trim();
        User user = accounts.get(name);
        if (user == null) {
            throw new IllegalArgumentException("Account not found. Please create an account first.");
        }
        if (user.getRole() != role || !user.passwordMatches(password)) {
            throw new IllegalArgumentException("Incorrect password or account type.");
        }
        return user;
    }

    public int getAccountCount() {
        return accounts.size();
    }
}
