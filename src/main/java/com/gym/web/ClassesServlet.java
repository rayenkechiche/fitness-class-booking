package com.gym.web;

import com.gym.security.AuthService;
import com.gym.security.SecurityFilter;
import com.gym.service.BookingService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/app/classes"})
public class ClassesServlet extends HttpServlet {

    @EJB
    private BookingService bookingService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        SecurityFilter.ensureCsrfToken(session);

        Object flash = session.getAttribute("FLASH_MESSAGE");
        if (flash != null) {
            req.setAttribute("flashMessage", flash);
            session.removeAttribute("FLASH_MESSAGE");
        }

        req.setAttribute("classes", bookingService.findAllClasses());
        req.getRequestDispatcher("/WEB-INF/views/classes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        AuthService.SessionUser user = (session != null)
                ? (AuthService.SessionUser) session.getAttribute(SecurityFilter.SESSION_USER_KEY)
                : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        Long classId = Long.parseLong(req.getParameter("classId"));

        try {
            if ("book".equals(action)) {
                bookingService.bookClass(classId, user.id());
                session.setAttribute("FLASH_MESSAGE", "Booking confirmed.");
            } else if ("waitlist".equals(action)) {
                bookingService.joinWaitlist(classId, user.id());
                session.setAttribute("FLASH_MESSAGE", "Added to waitlist.");
            }
        } catch (RuntimeException ex) {
            session.setAttribute("FLASH_MESSAGE", ex.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/app/classes");
    }
}