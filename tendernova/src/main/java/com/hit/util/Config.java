package com.hit.util;

import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        loadRequired("db.properties");
        loadOptional("db.local.properties");
    }

    private Config() { }

    private static void loadRequired(String name) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) throw new IllegalStateException(name + " not found on classpath");
            PROPS.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static void loadOptional(String name) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(name)) {
            if (in != null) PROPS.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static String get(String key) { return PROPS.getProperty(key); }

    public static String get(String key, String fallback) {
        return PROPS.getProperty(key, fallback);
    }

    public static int getInt(String key, int fallback) {
        try { return Integer.parseInt(PROPS.getProperty(key, String.valueOf(fallback)).trim()); }
        catch (NumberFormatException e) { return fallback; }
    }
}
