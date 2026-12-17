package com.hit.web;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = "/*")
public class CsrfFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        javax.servlet.http.HttpSession session = req.getSession(true);
        if (session.getAttribute("csrf") == null) {
            byte[] buf = new byte[24];
            new java.security.SecureRandom().nextBytes(buf);
            session.setAttribute("csrf", java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(buf));
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String contentType = req.getContentType();
            boolean multipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");
            if (!multipart) {
                String expected = (String) session.getAttribute("csrf");
                String actual = req.getParameter("_csrf");
                if (expected == null || !expected.equals(actual)) {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF token.");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}