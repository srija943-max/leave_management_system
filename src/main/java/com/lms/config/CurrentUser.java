package com.lms.config;

import com.lms.model.User;
import com.lms.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/** Reads the logged-in user from the HTTP session. */
@Component
public class CurrentUser {
    public static final String SESSION_KEY = "userId";

    private final UserRepository userRepo;

    public CurrentUser(UserRepository userRepo) { this.userRepo = userRepo; }

    public User get(HttpSession session) {
        Object id = session.getAttribute(SESSION_KEY);
        if (id == null) return null;
        return userRepo.findById((Long) id).orElse(null);
    }
}
