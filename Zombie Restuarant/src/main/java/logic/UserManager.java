
package logic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles registering and logging in.
 * Accounts live in data/users.txt, one per line:  username|salt|passwordHash
 * Passwords are never stored as plain text: we store SHA-256(salt + password).
 */
public class UserManager {
    public static final int MIN_NAME = 3;
    public static final int MAX_NAME = 12;
    public static final int MIN_PASSWORD = 4;

    private static final Path DEFAULT_FILE = Paths.get("data", "users.txt");

    private final Path file;
    // lower-case username -> {real username, salt, hash}
    private final Map<String, String[]> accounts = new LinkedHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public UserManager() {
        this(DEFAULT_FILE);
    }

    public UserManager(Path file) {
        this.file = file;
        load();
    }

    /** Creates a new account. Returns the username exactly as it was saved. */
    public String register(String username, String password) throws LoginException {
        username = username.trim();
        if (username.length() < MIN_NAME || username.length() > MAX_NAME) {
            throw new LoginException("Username must be " + MIN_NAME + " to " + MAX_NAME + " characters.");
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            throw new LoginException("Username can only use letters, numbers and _.");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new LoginException("Password must be at least " + MIN_PASSWORD + " characters.");
        }
        if (accounts.containsKey(username.toLowerCase())) {
            throw new LoginException("That username is already taken.");
        }

        String salt = newSalt();
        String[] account = {username, salt, hash(salt, password)};
        accounts.put(username.toLowerCase(), account);
        try {
            append(account);
        } catch (IOException e) {
            accounts.remove(username.toLowerCase());
            throw new LoginException("Could not save the account: " + e.getMessage());
        }
        return username;
    }

    /** Checks the password. Returns the username exactly as it was registered. */
    public String login(String username, String password) throws LoginException {
        String[] account = accounts.get(username.trim().toLowerCase());
        // Same message for "no such user" and "wrong password" so nobody can guess usernames.
        if (account == null || !MessageDigest.isEqual(
                hash(account[1], password).getBytes(StandardCharsets.UTF_8),
                account[2].getBytes(StandardCharsets.UTF_8))) {
            throw new LoginException("Wrong username or password.");
        }
        return account[0];
    }

    // ------------------------------------------------------------------ file + hashing

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    accounts.put(parts[0].toLowerCase(), parts);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + file + ": " + e.getMessage());
        }
    }

    private void append(String[] account) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        List<String> lines = new ArrayList<>();
        lines.add(String.join("|", account));
        Files.write(file, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private String newSalt() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return toHex(bytes);
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);   // SHA-256 exists in every Java
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
