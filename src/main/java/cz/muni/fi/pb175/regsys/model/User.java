package cz.muni.fi.pb175.regsys.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

public record User(Long id, String name, String passwordHash) implements Serializable {
    public User(Long id, String name, String passwordHash) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public User(String name, String password) {
        this(null, name, getPasswordHash(password));
    }

    private static String getPasswordHash(String pwd) {
        final String sha = "SHA-256";
        try {
            MessageDigest digest = MessageDigest.getInstance(sha);
            byte[] hashBytes = digest.digest(pwd.getBytes(StandardCharsets.UTF_8));

            // Convert bytes to hex
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Invalid algorithm: " + sha, e);
        }
    }

    public boolean verifyPassword(String password) {
        return passwordHash.equals(getPasswordHash(password));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        User user = (User) o;
        return Objects.equals(name, user.name());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                '}';
    }
}
