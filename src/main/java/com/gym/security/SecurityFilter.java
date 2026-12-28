package com.gym.security;

import com.gym.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter(urlPatterns = {"/app/*", "/api/*"})
public class SecurityFilter implements Filter {

    public static final String SESSION_USER_KEY = "AUTH_USER";
    public static final String CSRF_TOKEN_KEY = "CSRF_TOKEN";
    private static final SecureRandom RNG = new SecureRandom();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String method = request.getMethod();

        if (path.startsWith("/api/auth/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        AuthService.SessionUser user = (session != null)
                ? (AuthService.SessionUser) session.getAttribute(SESSION_USER_KEY)
                : null;

        boolean isApi = path.startsWith("/api/");

        if (user == null) {
            if (isApi) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Authentication required\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        if (path.startsWith("/app/admin") && user.role() != User.Role.ADMIN) {
            if (isApi) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Forbidden\"}");
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }

        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
            String expected = (String) session.getAttribute(CSRF_TOKEN_KEY);
            String provided = request.getHeader("X-CSRF-Token");
            if (provided == null || provided.isBlank()) {
                provided = request.getParameter("_csrf");
            }
            if (expected == null || provided == null || !expected.equals(provided)) {
                if (isApi) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"error\":\"Invalid CSRF token\"}");
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                }
                return;
            }
        }

        chain.doFilter(req, res);
    }

    public static String ensureCsrfToken(HttpSession session) {
        String token = (String) session.getAttribute(CSRF_TOKEN_KEY);
        if (token == null) {
            byte[] buf = new byte[24];
            RNG.nextBytes(buf);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
            session.setAttribute(CSRF_TOKEN_KEY, token);
        }
        return token;
    }
}