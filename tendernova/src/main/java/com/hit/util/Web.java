package com.hit.util;

import com.hit.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

public final class Web {
    private static final SecureRandom RANDOM = new SecureRandom();

    private Web() { }

    public static void view(HttpServletRequest req, HttpServletResponse res, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + path + ".jsp").forward(req, res);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse res, String path) throws IOException {
        res.sendRedirect(req.getContextPath() + path);
    }

    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static long longParam(HttpServletRequest req, String name) {
        try { return Long.parseLong(param(req, name)); } catch (NumberFormatException e) { return 0L; }
    }

    public static java.math.BigDecimal decimalParam(HttpServletRequest req, String name) {
        try { return new java.math.BigDecimal(param(req, name)); } catch (Exception e) { return null; }
    }

    public static User user(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    public static void flash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flash", message);
    }

    public static String csrf(HttpServletRequest req) {
        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            byte[] buf = new byte[24];
            RANDOM.nextBytes(buf);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
            session.setAttribute("csrf", token);
        }
        return token;
    }

    public static String role(HttpServletRequest req) {
        User u = user(req);
        return u == null ? null : u.getRole();
    }

    /** For multipart requests, call after the parts have been parsed. */
    public static boolean verifyCsrf(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute("csrf");
        String actual = req.getParameter("_csrf");
        return expected != null && expected.equals(actual);
    }
}