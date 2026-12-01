package com.edushare.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 密码摘要工具：SHA-256(用户名:明文密码)，与 SQL 种子数据保持一致
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String username, String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((username + ":" + rawPassword).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    public static boolean matches(String username, String rawPassword, String storedHash) {
        return storedHash != null && storedHash.equalsIgnoreCase(hash(username, rawPassword));
    }
}
