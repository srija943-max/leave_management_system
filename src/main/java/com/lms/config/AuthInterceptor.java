package com.lms.config;

import com.lms.model.Role;
import com.lms.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Sends logged-out users to /login and stops users opening another role's pages. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final CurrentUser currentUser;

    public AuthInterceptor(CurrentUser currentUser) { this.currentUser = currentUser; }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        User user = currentUser.get(req.getSession());
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        Role needed = path.startsWith("/admin") ? Role.ADMIN
                    : path.startsWith("/faculty") ? Role.FACULTY
                    : path.startsWith("/student") ? Role.STUDENT : null;
        if (needed != null && user.getRole() != needed) {
            res.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        return true;
    }
}
