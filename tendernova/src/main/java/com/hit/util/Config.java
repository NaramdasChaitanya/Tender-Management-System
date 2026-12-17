package com.hit.util;

import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties not found on classpath");
            PROPS.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Config() { }

    public static String get(String key) { return PROPS.getProperty(key); }

    public static String get(String key, String fallback) {
        return PROPS.getProperty(key, fallback);
    }

    public static int getInt(String key, int fallback) {
        try { return Integer.parseInt(PROPS.getProperty(key, String.valueOf(fallback)).trim()); }
        catch (NumberFormatException e) { return fallback; }
    }
}