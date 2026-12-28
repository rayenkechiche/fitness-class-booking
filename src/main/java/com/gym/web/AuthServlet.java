package com.gym.web;

import com.gym.security.AuthService;
import com.gym.security.SecurityFilter;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class AuthServlet extends HttpServlet {

    @EJB
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        HttpSession session = req.getSession(true);
        SecurityFilter.ensureCsrfToken(session);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                String expected = (String) session.getAttribute(SecurityFilter.CSRF_TOKEN_KEY);
                String provided = req.getParameter("_csrf");
                if (expected == null || !expected.equals(provided)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        AuthService.SessionUser user = authService.authenticate(email, password);

        if (user == null) {
            req.setAttribute("error", "Invalid email or password.");
            HttpSession session = req.getSession(true);
            SecurityFilter.ensureCsrfToken(session);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = req.getSession(true);
        newSession.setAttribute(SecurityFilter.SESSION_USER_KEY, user);
        SecurityFilter.ensureCsrfToken(newSession);

        resp.sendRedirect(req.getContextPath() + "/app/classes");
    }
}