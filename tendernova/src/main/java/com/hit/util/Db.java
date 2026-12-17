package com.hit.util;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Small JDBC helper: one connection per operation, always closed. */
public final class Db {
    public interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    static {
        try { Class.forName(Config.get("db.driver", "com.mysql.cj.jdbc.Driver")); }
        catch (ClassNotFoundException e) { throw new ExceptionInInitializerError(e); }
    }

    private Db() { }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(
                Config.get("db.url"), Config.get("db.user"), Config.get("db.password"));
    }

    public static <T> List<T> list(String sql, RowMapper<T> mapper, Object... params) {
        List<T> out = new ArrayList<>();
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapper.map(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    public static <T> T one(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = list(sql, mapper, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static int update(String sql, Object... params) {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    public static long insert(String sql, Object... params) {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    public static long count(String sql, Object... params) {
        Long value = one(sql, rs -> rs.getLong(1), params);
        return value == null ? 0L : value;
    }

    public static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) ps.setObject(i + 1, null);
            else if (p instanceof java.sql.Date) ps.setDate(i + 1, (java.sql.Date) p);
            else if (p instanceof java.sql.Timestamp) ps.setTimestamp(i + 1, (java.sql.Timestamp) p);
            else ps.setObject(i + 1, p);
        }
    }
}