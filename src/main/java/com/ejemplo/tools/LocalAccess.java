package com.ejemplo.tools;

import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LocalAccess {
    private static final Path FILE = Path.of(System.getProperty("user.home"), ".sistemabancario-demo.properties");

    private static Properties read() throws IOException {
        Properties p = new Properties();
        if (Files.exists(FILE))
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
            }
        return p;
    }

    private static String hash(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
        try {
            return Base64.getEncoder().encodeToString(
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean exists(String email) throws IOException {
        return read().containsKey(email.toLowerCase(Locale.ROOT));
    }

    public static void save(String email, int id, String password) throws Exception {
        Properties p = read();
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        p.setProperty(email.toLowerCase(Locale.ROOT),
                id + ":" + Base64.getEncoder().encodeToString(salt) + ":" + hash(password, salt));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Solo demostracion local");
        }
    }

    public static void rename(String oldEmail, String newEmail) throws IOException {
        Properties p = read();
        String oldKey = oldEmail.toLowerCase(Locale.ROOT), newKey = newEmail.toLowerCase(Locale.ROOT);
        if (oldKey.equals(newKey))
            return;
        if (p.containsKey(newKey) || !p.containsKey(oldKey))
            throw new IOException("Acceso local no disponible");
        p.setProperty(newKey, p.getProperty(oldKey));
        p.remove(oldKey);
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Solo demostracion local");
        }
    }

    public static int login(String email, String password) throws Exception {
        String v = read().getProperty(email.toLowerCase(Locale.ROOT));
        if (v == null)
            return 0;
        String[] a = v.split(":");
        return MessageDigest.isEqual(a[2].getBytes(java.nio.charset.StandardCharsets.UTF_8),
                hash(password, Base64.getDecoder().decode(a[1])).getBytes(java.nio.charset.StandardCharsets.UTF_8))
                        ? Integer.parseInt(a[0])
                        : 0;
    }
}